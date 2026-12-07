package dao;

import db.Koneksi;
import db.Sql;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.*;

// Akun tidak memakai Dao<T, ID> karena menambah akun butuh password, sedangkan tambah(T) hanya menerima satu data.
public class AkunDaoMySql {
    // Aturan bisnis: hanya ada satu Admin (super admin). Akun baru selalu Petugas.
    public static final String PESAN_ADMIN = "Admin hanya boleh satu akun.";
    private final Koneksi koneksi;

    public AkunDaoMySql(Koneksi koneksi) { this.koneksi = koneksi; }

    // Peran di database menentukan subclass yang dibuat: Admin atau Petugas.
    private Akun akun(String nama, String peran) {
        return peran.equals("Admin") ? new Admin(nama) : new Petugas(nama);
    }

    public List<Akun> semua() {
        List<Akun> daftar = new ArrayList<>();
        try (Connection db = koneksi.buka(); Statement p = db.createStatement();
             ResultSet r = p.executeQuery("SELECT username, peran FROM akun ORDER BY username")) {
            while (r.next()) daftar.add(akun(r.getString(1), r.getString(2)));
            return daftar;
        } catch (SQLException e) { throw Sql.pesan(e); }
    }

    public Akun login(String nama, char[] sandi) {
        try (Connection db = koneksi.buka();
             PreparedStatement p = Sql.perintah(db, "SELECT username, peran, sandi FROM akun WHERE username = ?", nama);
             ResultSet r = p.executeQuery()) {
            if (r.next() && new String(sandi).equals(r.getString(3))) return akun(r.getString(1), r.getString(2));
            throw new IllegalArgumentException("Username atau password salah.");
        } catch (SQLException e) { throw Sql.pesan(e); }
        finally { Arrays.fill(sandi, '\0'); }
    }

    public void tambah(Akun akun, char[] sandi) {
        // Akun baru tidak boleh Admin, karena Admin sudah ada satu.
        if (akun.admin()) throw new IllegalArgumentException(PESAN_ADMIN);
        try (Connection db = koneksi.buka()) {
            if (sandi.length < 8 || new String(sandi).isBlank()) throw new IllegalArgumentException("Gunakan password minimal 8 karakter.");
            Sql.ubah(db, "INSERT INTO akun (username, peran, sandi) VALUES (?, ?, ?)",
                    akun.nama(), akun.peran(), new String(sandi));
        } catch (SQLException e) { throw Sql.pesan(e); }
        finally { Arrays.fill(sandi, '\0'); }
    }

    // gantiPeran true: ubah peran akun. false: hapus akun.
    public void atur(Akun target, boolean gantiPeran) {
        // Petugas tidak boleh dijadikan Admin, karena Admin hanya satu.
        if (gantiPeran && !target.admin()) throw new IllegalArgumentException(PESAN_ADMIN);
        try (Connection db = koneksi.buka()) {
            // Admin satu-satunya tidak boleh diturunkan atau dihapus supaya aplikasi tidak kehilangan pengelola.
            if (target.admin() && Sql.angka(db, "SELECT COUNT(*) FROM akun WHERE peran = 'Admin'") <= 1) {
                throw new IllegalArgumentException(PESAN_ADMIN + " Admin ini tidak bisa diturunkan atau dihapus.");
            }
            if (gantiPeran) {
                Sql.satu(Sql.ubah(db, "UPDATE akun SET peran = ? WHERE username = ?", target.gantiPeran().peran(), target.nama()));
            } else {
                Sql.satu(Sql.ubah(db, "DELETE FROM akun WHERE username = ?", target.nama()));
            }
        } catch (SQLException e) { throw Sql.pesan(e); }
    }
}
