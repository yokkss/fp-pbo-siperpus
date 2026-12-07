package app;

import dao.*;
import db.Koneksi;
import db.Sql;
import java.sql.Connection;
import java.sql.SQLException;
import service.PeminjamanService;

// Merangkai semua DAO dan service dalam satu objek yang dipakai tampilan.
public class DataPerpustakaan {
    private final Koneksi koneksi = new Koneksi();
    public final BukuDaoMySql buku = new BukuDaoMySql(koneksi);
    public final AnggotaDaoMySql anggota = new AnggotaDaoMySql(koneksi);
    public final KategoriDaoMySql kategori = new KategoriDaoMySql(koneksi);
    public final KelasDaoMySql kelas = new KelasDaoMySql(koneksi);
    public final PenerbitDaoMySql penerbit = new PenerbitDaoMySql(koneksi);
    public final AkunDaoMySql akun = new AkunDaoMySql(koneksi);
    public final PeminjamanDaoMySql pinjaman = new PeminjamanDaoMySql(koneksi);
    public final PeminjamanService transaksi = new PeminjamanService(pinjaman);

    // Baca ulang semua data dari MySQL. Dipanggil setiap kali sebuah menu dibuka.
    public void muat() {
        try (Connection db = koneksi.buka()) {
            kategori.muat(db);
            kelas.muat(db);
            penerbit.muat(db);
            buku.muat(db);
            anggota.muat(db);
            pinjaman.muat(db, anggota.semua(), buku.semua());
        } catch (SQLException masalah) {
            throw Sql.pesan(masalah);
        }
    }
}
