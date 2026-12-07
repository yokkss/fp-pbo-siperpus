package dao;

import db.Koneksi;
import db.Sql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Buku;
import model.Penerbit;

// BukuDao sudah mewarisi Dao<Buku, String>. Penulisan implements di sini menegaskan tipe ID-nya.
public class BukuDaoMySql extends BukuDao implements Dao<Buku, String> {
    private final Koneksi koneksi;

    public BukuDaoMySql(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    // Baca semua buku dari MySQL ke memori (cache). Dipanggil tiap kali menu dibuka.
    public void muat(Connection sambungan) throws SQLException {
        String sql = """
                SELECT buku.isbn, buku.judul, buku.penulis, kategori.nama AS kategori,
                       penerbit.nama AS penerbit, penerbit.kota, buku.stok
                FROM buku JOIN kategori ON buku.kategori_id = kategori.id
                          JOIN penerbit ON buku.penerbit_id = penerbit.id
                ORDER BY buku.judul, buku.isbn
                """;
        kosongkan();
        try (PreparedStatement perintah = sambungan.prepareStatement(sql);
             ResultSet hasil = perintah.executeQuery()) {
            // Setiap baris hasil SELECT menjadi satu objek Buku.
            while (hasil.next()) {
                super.tambah(new Buku(hasil.getString("isbn"), hasil.getString("judul"),
                        hasil.getString("penulis"), hasil.getString("kategori"),
                        new Penerbit(hasil.getString("penerbit"), hasil.getString("kota")), hasil.getInt("stok")));
            }
        }
    }

    @Override
    public void tambah(Buku buku) {
        // Urutan: simpan ke MySQL dulu. Kalau gagal, exception muncul dan memori tidak berubah.
        jalankan("""
                INSERT INTO buku (isbn, judul, penulis, kategori_id, penerbit_id, stok)
                VALUES (?, ?, ?, (SELECT id FROM kategori WHERE nama = ?), (SELECT id FROM penerbit WHERE nama = ?), ?)
                """, buku.isbn(), buku.judul(), buku.penulis(), buku.kategori(), buku.penerbit().nama(), buku.stok());
        super.tambah(buku);
    }

    @Override
    public void ganti(Buku lama, Buku baru) {
        pastikanAda(lama);
        jalankan("""
                UPDATE buku SET isbn = ?, judul = ?, penulis = ?,
                    kategori_id = (SELECT id FROM kategori WHERE nama = ?),
                    penerbit_id = (SELECT id FROM penerbit WHERE nama = ?), stok = ?
                WHERE isbn = ?
                """, baru.isbn(), baru.judul(), baru.penulis(), baru.kategori(), baru.penerbit().nama(),
                baru.stok(), lama.isbn());
        super.ganti(lama, baru);
    }

    @Override
    public void hapus(Buku buku) {
        pastikanAda(buku);
        jalankan("DELETE FROM buku WHERE isbn = ?", buku.isbn());
        super.hapus(buku);
    }

    // Menjalankan satu perintah yang harus mengenai tepat satu baris.
    private void jalankan(String sql, Object... nilai) {
        try (Connection sambungan = koneksi.buka()) {
            Sql.satu(Sql.ubah(sambungan, sql, nilai));
        } catch (SQLException masalah) {
            throw Sql.pesan(masalah);
        }
    }
}
