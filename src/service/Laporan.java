package service;

import dao.Dao;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import model.Peminjaman;
import static util.Validasi.pastikan;

// Kerangka semua laporan. Subclass menentukan judul, kolom, isi baris, dan ringkasannya.
// Layar Laporan cukup memegang objek Laporan dan memanggil buat() tanpa tahu jenisnya.
public abstract class Laporan {
    protected final Dao<Peminjaman, Integer> sumber;

    protected Laporan(Dao<Peminjaman, Integer> sumber) {
        this.sumber = sumber;
    }

    public abstract String judul();

    public abstract List<String> kolom();

    public abstract List<BarisLaporan> buat(LocalDate dari, LocalDate sampai);

    // Teks total di bawah tabel, misalnya jumlah transaksi atau total denda.
    public abstract String ringkasan(List<BarisLaporan> hasil);

    // Transaksi yang tanggal pinjamnya berada di dalam periode, dari sampai sampai (keduanya termasuk).
    protected Stream<Peminjaman> dalamPeriode(LocalDate dari, LocalDate sampai) {
        pastikan(dari != null && sampai != null, "Pilih tanggal Dari dan Sampai.");
        pastikan(!dari.isAfter(sampai), "Tanggal Dari tidak boleh setelah tanggal Sampai.");
        return sumber.semua().stream()
                .filter(pinjam -> !pinjam.tanggalPinjam.isBefore(dari) && !pinjam.tanggalPinjam.isAfter(sampai));
    }

    protected static long jumlahNilai(List<BarisLaporan> hasil) {
        return hasil.stream().mapToLong(BarisLaporan::nilai).sum();
    }

    // ComboBox menampilkan judul laporan lewat toString().
    @Override
    public String toString() { return judul(); }
}
