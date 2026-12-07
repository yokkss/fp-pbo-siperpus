package dao;

import db.Koneksi;
import db.Sql;
import java.sql.*;

// Nama kategori sekaligus menjadi ID-nya.
public class KategoriDaoMySql extends DaoMemori<String, String> implements Dao<String, String> {
    private final Koneksi koneksi;

    public KategoriDaoMySql(Koneksi koneksi) {
        super(nama -> nama);
        this.koneksi = koneksi;
    }

    // Baca semua kategori dari MySQL ke memori.
    public void muat(Connection db) throws SQLException {
        kosongkan();
        try (Statement p = db.createStatement(); ResultSet r = p.executeQuery("SELECT nama FROM kategori ORDER BY nama")) {
            while (r.next()) super.tambah(r.getString(1));
        }
    }

    @Override
    public void tambah(String nama) {
        jalankan("INSERT INTO kategori (nama) VALUES (?)", nama);
    }

    @Override
    public void ganti(String lama, String baru) {
        jalankan("UPDATE kategori SET nama = ? WHERE nama = ?", baru, lama);
    }

    @Override
    public void hapus(String nama) {
        jalankan("DELETE FROM kategori WHERE nama = ?", nama);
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
