package service;

import dao.Dao;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import model.Buku;
import model.Peminjaman;

// Judul yang paling sering dipinjam dalam periode. Setiap eksemplar yang dipinjam dihitung satu kali.
public class LaporanBukuTerpopuler extends Laporan {
    private static final int JUMLAH_TERATAS = 10;

    public LaporanBukuTerpopuler(Dao<Peminjaman, Integer> sumber) {
        super(sumber);
    }

    @Override
    public String judul() { return "Buku terpopuler"; }

    @Override
    public List<String> kolom() {
        return List.of("Peringkat", "Judul", "Penulis", "Kategori", "Dipinjam (kali)");
    }

    @Override
    // Alur: ambil transaksi dalam periode -> gabung semua detail -> hitung per buku -> urutkan -> ambil 10 teratas.
    public List<BarisLaporan> buat(LocalDate dari, LocalDate sampai) {
        // groupingBy mengelompokkan detail per buku, counting() menghitung anggota tiap kelompok.
        Map<Buku, Long> jumlahPerBuku = dalamPeriode(dari, sampai)
                .flatMap(pinjam -> pinjam.detail.stream())
                .collect(Collectors.groupingBy(detail -> detail.buku, Collectors.counting()));
        List<Map.Entry<Buku, Long>> urut = jumlahPerBuku.entrySet().stream()
                .sorted(Map.Entry.<Buku, Long>comparingByValue().reversed()
                        .thenComparing(entri -> entri.getKey().judul()))
                .limit(JUMLAH_TERATAS)
                .collect(Collectors.toList());
        return IntStream.range(0, urut.size())
                .mapToObj(i -> {
                    Buku buku = urut.get(i).getKey();
                    long kali = urut.get(i).getValue();
                    return new BarisLaporan(List.of(String.valueOf(i + 1), buku.judul(), buku.penulis(),
                            buku.kategori(), String.valueOf(kali)), kali);
                })
                .collect(Collectors.toList());
    }

    @Override
    public String ringkasan(List<BarisLaporan> hasil) {
        return hasil.size() + " judul teratas · dipinjam " + jumlahNilai(hasil) + " kali";
    }
}
