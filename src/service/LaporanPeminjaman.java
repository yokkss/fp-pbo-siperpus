package service;

import dao.Dao;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.Peminjaman;

// Daftar transaksi peminjaman dalam periode, transaksi terbaru di atas.
public class LaporanPeminjaman extends Laporan {
    public LaporanPeminjaman(Dao<Peminjaman, Integer> sumber) {
        super(sumber);
    }

    @Override
    public String judul() { return "Laporan peminjaman"; }

    @Override
    public List<String> kolom() {
        return List.of("No", "Tanggal pinjam", "Anggota", "Jumlah buku", "Jatuh tempo", "Status");
    }

    @Override
    public List<BarisLaporan> buat(LocalDate dari, LocalDate sampai) {
        return dalamPeriode(dari, sampai)
                .sorted(Comparator.comparingInt((Peminjaman pinjam) -> pinjam.id).reversed())
                .map(pinjam -> new BarisLaporan(List.of("#" + pinjam.id, pinjam.tanggalPinjam.toString(),
                        pinjam.anggota.nama(), String.valueOf(pinjam.detail.size()), pinjam.jatuhTempo().toString(),
                        status(pinjam)), pinjam.detail.size()))
                .collect(Collectors.toList());
    }

    private String status(Peminjaman pinjam) {
        long belumKembali = pinjam.detail.stream().filter(detail -> detail.tanggalKembali() == null).count();
        return belumKembali == 0 ? "Selesai" : belumKembali + " buku belum kembali";
    }

    @Override
    public String ringkasan(List<BarisLaporan> hasil) {
        return hasil.size() + " transaksi · " + jumlahNilai(hasil) + " buku dipinjam";
    }
}
