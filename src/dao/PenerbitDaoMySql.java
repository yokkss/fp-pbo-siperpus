package dao;

import db.Koneksi;
import db.Sql;
import java.sql.*;
import model.Penerbit;

// Nama penerbit menjadi ID-nya. Polanya sama dengan KelasDaoMySql.
public class PenerbitDaoMySql extends DaoMemori<Penerbit, String> implements Dao<Penerbit, String> {
    private final Koneksi koneksi;

    public PenerbitDaoMySql(Koneksi koneksi) {
        super(Penerbit::nama);
        this.koneksi = koneksi;
    }

    // Baca semua penerbit dari MySQL ke memori.
    public void muat(Connection db) throws SQLException {
        kosongkan();
        try (Statement p = db.createStatement();
             ResultSet r = p.executeQuery("SELECT nama, kota FROM penerbit ORDER BY nama")) {
            while (r.next()) super.tambah(new Penerbit(r.getString(1), r.getString(2)));
        }
    }

    @Override
    public void tambah(Penerbit penerbit) {
        jalankan("INSERT INTO penerbit (nama, kota) VALUES (?, ?)", penerbit.nama(), penerbit.kota());
    }

    @Override
    public void ganti(Penerbit lama, Penerbit baru) {
        jalankan("UPDATE penerbit SET nama = ?, kota = ? WHERE nama = ?", baru.nama(), baru.kota(), lama.nama());
    }

    @Override
    public void hapus(Penerbit penerbit) {
        try (Connection db = koneksi.buka()) {
            // Penerbit yang masih dipakai buku tidak boleh dihapus. Pesannya dibuat jelas sebelum MySQL menolak.
            int dipakai = Sql.angka(db, "SELECT COUNT(*) FROM buku WHERE penerbit_id = (SELECT id FROM penerbit WHERE nama = ?)",
                    penerbit.nama());
            if (dipakai > 0) {
                throw new IllegalArgumentException("Penerbit " + penerbit.nama() + " masih dipakai " + dipakai
                        + " buku, jadi tidak bisa dihapus. Ganti penerbit bukunya dulu.");
            }
            Sql.satu(Sql.ubah(db, "DELETE FROM penerbit WHERE nama = ?", penerbit.nama()));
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
