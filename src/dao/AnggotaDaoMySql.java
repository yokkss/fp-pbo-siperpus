package dao;

import db.Koneksi;
import db.Sql;
import java.sql.*;
import model.Anggota;
import model.Kelas;

// Nomor anggota menjadi ID-nya.
public class AnggotaDaoMySql extends DaoMemori<Anggota, String> implements Dao<Anggota, String> {
    private final Koneksi koneksi;

    public AnggotaDaoMySql(Koneksi koneksi) {
        super(Anggota::nomor);
        this.koneksi = koneksi;
    }

    public void muat(Connection db) throws SQLException {
        kosongkan();
        // JOIN dengan tabel kelas supaya setiap Anggota membawa objek Kelas-nya.
        try (Statement p = db.createStatement();
             ResultSet r = p.executeQuery("""
                     SELECT anggota.nomor, anggota.nama, anggota.kontak, kelas.nama
                     FROM anggota JOIN kelas ON anggota.kelas_id = kelas.id
                     ORDER BY anggota.nama, anggota.nomor
                     """)) {
            while (r.next()) {
                super.tambah(new Anggota(r.getString(1), r.getString(2), r.getString(3), new Kelas(r.getString(4))));
            }
        }
    }

    @Override
    public void tambah(Anggota anggota) {
        jalankan("INSERT INTO anggota (nomor, nama, kontak, kelas_id) "
                + "VALUES (?, ?, ?, (SELECT id FROM kelas WHERE nama = ?))",
                anggota.nomor(), anggota.nama(), anggota.kontak(), anggota.kelas().nama());
    }

    @Override
    public void ganti(Anggota lama, Anggota baru) {
        jalankan("UPDATE anggota SET nomor = ?, nama = ?, kontak = ?, "
                + "kelas_id = (SELECT id FROM kelas WHERE nama = ?) WHERE nomor = ?",
                baru.nomor(), baru.nama(), baru.kontak(), baru.kelas().nama(), lama.nomor());
    }

    @Override
    public void hapus(Anggota anggota) {
        jalankan("DELETE FROM anggota WHERE nomor = ?", anggota.nomor());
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
