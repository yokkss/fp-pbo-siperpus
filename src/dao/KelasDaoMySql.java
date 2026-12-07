package dao;

import db.Koneksi;
import db.Sql;
import java.sql.*;
import model.Kelas;

// Nama kelas menjadi ID-nya, sama seperti kategori. Polanya: ubah MySQL dulu, data memori dimuat ulang saat menu dibuka.
public class KelasDaoMySql extends DaoMemori<Kelas, String> implements Dao<Kelas, String> {
    private final Koneksi koneksi;

    public KelasDaoMySql(Koneksi koneksi) {
        super(Kelas::nama);
        this.koneksi = koneksi;
    }

    // Baca semua kelas dari MySQL ke memori.
    public void muat(Connection db) throws SQLException {
        kosongkan();
        try (Statement p = db.createStatement(); ResultSet r = p.executeQuery("SELECT nama FROM kelas ORDER BY nama")) {
            while (r.next()) super.tambah(new Kelas(r.getString(1)));
        }
    }

    @Override
    public void tambah(Kelas kelas) {
        jalankan("INSERT INTO kelas (nama) VALUES (?)", kelas.nama());
    }

    @Override
    public void ganti(Kelas lama, Kelas baru) {
        jalankan("UPDATE kelas SET nama = ? WHERE nama = ?", baru.nama(), lama.nama());
    }

    @Override
    public void hapus(Kelas kelas) {
        try (Connection db = koneksi.buka()) {
            // Kelas yang masih dipakai anggota tidak boleh dihapus. Pesannya dibuat jelas sebelum MySQL menolak.
            int dipakai = Sql.angka(db, "SELECT COUNT(*) FROM anggota WHERE kelas_id = (SELECT id FROM kelas WHERE nama = ?)",
                    kelas.nama());
            if (dipakai > 0) {
                throw new IllegalArgumentException("Kelas " + kelas.nama() + " masih dipakai " + dipakai
                        + " anggota, jadi tidak bisa dihapus. Pindahkan anggotanya ke kelas lain dulu.");
            }
            Sql.satu(Sql.ubah(db, "DELETE FROM kelas WHERE nama = ?", kelas.nama()));
        } catch (SQLException masalah) {
            throw Sql.pesan(masalah);
        }
    }

    // Menjalankan satu perintah yang harus mengenai tepat satu baris.
    private void jalankan(String sql, Object... nilai) {
        try (Connection db = koneksi.buka()) {
            Sql.satu(Sql.ubah(db, sql, nilai));
        } catch (SQLException masalah) {
            throw Sql.pesan(masalah);
        }
    }
}
