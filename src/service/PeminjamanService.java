package service;

import dao.PeminjamanDaoMySql;
import exception.BatasPinjamException;
import exception.TanggalTidakValidException;
import model.*;
import java.time.LocalDate;
import java.util.List;
import static util.Validasi.pastikan;

// Aturan peminjaman yang bisa diperiksa tanpa database. Pemeriksaan stok dan kuota ada di PeminjamanDaoMySql.simpan().
public class PeminjamanService {
    private final PeminjamanDaoMySql dao;

    public PeminjamanService(PeminjamanDaoMySql dao) { this.dao = dao; }

    // Jumlah eksemplar buku yang belum dikembalikan: telusuri semua detail dengan stream.
    public int jumlahDipinjam(Buku buku) {
        return (int) dao.semua().stream()
                .flatMap(transaksi -> transaksi.detail.stream())
                .filter(detail -> detail.buku == buku && detail.tanggalKembali() == null)
                .count();
    }

    public int tersedia(Buku buku) { return buku.stok() - jumlahDipinjam(buku); }

    // Jumlah buku anggota yang belum dikembalikan.
    public long jumlahAktif(Anggota anggota) {
        return dao.semua().stream()
                .filter(transaksi -> transaksi.anggota == anggota)
                .flatMap(transaksi -> transaksi.detail.stream())
                .filter(detail -> detail.tanggalKembali() == null)
                .count();
    }

    public Peminjaman pinjam(Anggota anggota, List<Buku> pilihan) {
        return pinjam(anggota, pilihan, LocalDate.now());
    }

    public Peminjaman pinjam(Anggota anggota, List<Buku> pilihan, LocalDate tanggal) {
        pastikan(anggota != null, "Pilih anggota.");
        pastikan(!pilihan.isEmpty(), "Pilih minimal satu buku.");
        if (pilihan.size() > Peminjaman.BATAS_BUKU) {
            throw BatasPinjamException.satuTransaksi(anggota.nama(), pilihan.size(), Peminjaman.BATAS_BUKU);
        }
        periksaTanggalPinjam(tanggal);
        return dao.simpan(anggota, tanggal, pilihan);
    }

    public void kembalikan(Peminjaman transaksi, DetailPeminjaman item, LocalDate tanggal) {
        periksaTanggalKembali(transaksi, tanggal);
        dao.kembalikan(transaksi, item, tanggal);
    }

    public void periksaTanggalPinjam(LocalDate tanggal) {
        if (tanggal == null) throw new TanggalTidakValidException("Tanggal pinjam belum dipilih.");
        if (tanggal.isAfter(LocalDate.now())) {
            throw new TanggalTidakValidException("Tanggal pinjam " + tanggal + " melebihi hari ini.");
        }
    }

    public void periksaTanggalKembali(Peminjaman transaksi, LocalDate tanggal) {
        if (tanggal == null) throw new TanggalTidakValidException("Tanggal kembali belum dipilih.");
        if (tanggal.isBefore(transaksi.tanggalPinjam)) {
            throw new TanggalTidakValidException("Tanggal kembali " + tanggal
                    + " lebih awal dari tanggal pinjam " + transaksi.tanggalPinjam + ".");
        }
        if (tanggal.isAfter(LocalDate.now())) {
            throw new TanggalTidakValidException("Tanggal kembali " + tanggal + " melebihi hari ini.");
        }
    }
}
