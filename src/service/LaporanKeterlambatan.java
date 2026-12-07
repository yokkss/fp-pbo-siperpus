package service;

import dao.Dao;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.DetailPeminjaman;
import model.Peminjaman;
import util.Rupiah;

// Buku yang dikembalikan terlambat, atau belum dikembalikan padahal lewat jatuh tempo, beserta dendanya.
// Denda terbesar tampil paling atas.
public class LaporanKeterlambatan extends Laporan {
    public LaporanKeterlambatan(Dao<Peminjaman, Integer> sumber) {
        super(sumber);
    }

    @Override
    public String judul() { return "Laporan keterlambatan"; }

    @Override
    public List<String> kolom() {
        return List.of("No", "Anggota", "Judul", "Jatuh tempo", "Kembali", "Hari terlambat", "Denda");
    }

    @Override
    // Alur (stream): ambil detail -> buang yang tanpa denda -> urutkan denda terbesar -> ubah jadi baris tabel.
    public List<BarisLaporan> buat(LocalDate dari, LocalDate sampai) {
        return dalamPeriode(dari, sampai)
                .flatMap(pinjam -> pinjam.detail.stream().map(detail -> new Keterlambatan(pinjam, detail)))
                .filter(telat -> telat.denda() > 0)
                .sorted(Comparator.comparingLong(Keterlambatan::denda).reversed())
                .map(Keterlambatan::baris)
                .collect(Collectors.toList());
    }

    @Override
    public String ringkasan(List<BarisLaporan> hasil) {
        return hasil.size() + " buku terlambat · Total denda " + Rupiah.format(jumlahNilai(hasil));
    }

    // Buku yang belum kembali dihitung sampai hari ini, sama seperti denda berjalan di menu Pengembalian.
    private record Keterlambatan(Peminjaman pinjam, DetailPeminjaman detail) {
        LocalDate acuan() {
            return detail.tanggalKembali() == null ? LocalDate.now() : detail.tanggalKembali();
        }

        long denda() {
            return detail.denda(pinjam, acuan());
        }

        BarisLaporan baris() {
            String kembali = detail.tanggalKembali() == null ? "Belum kembali" : detail.tanggalKembali().toString();
            long hari = ChronoUnit.DAYS.between(pinjam.jatuhTempo(), acuan());
            return new BarisLaporan(List.of("#" + pinjam.id, pinjam.anggota.nama(), detail.buku.judul(),
                    pinjam.jatuhTempo().toString(), kembali, String.valueOf(hari), Rupiah.format(denda())), denda());
        }
    }
}
