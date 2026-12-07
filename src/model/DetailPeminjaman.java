package model;

import java.time.LocalDate;

// Satu eksemplar buku dalam sebuah transaksi.
public class DetailPeminjaman {
    // Aturan bisnis: denda Rp10.000 per buku per hari terlambat.
    public static final long DENDA_PER_HARI = 10_000L;
    // Tipe variabelnya interface, isinya DendaHarian. Kalau aturan denda berubah, cukup ganti baris ini.
    private static final PerhitunganDenda PERHITUNGAN = new DendaHarian();
    public final int urutan;
    public final Buku buku;
    private final LocalDate tanggalKembali;
    private final long dendaTersimpan;

    public DetailPeminjaman(int urutan, Buku buku, LocalDate tanggalKembali, long denda) {
        this.urutan = urutan;
        this.buku = buku;
        this.tanggalKembali = tanggalKembali;
        this.dendaTersimpan = denda;
    }

    public LocalDate tanggalKembali() { return tanggalKembali; }

    // Setelah buku dikembalikan, denda tetap sebesar nominal yang tersimpan.
    // Belum kembali: hitung denda berjalan sampai tanggal yang diberikan.
    public long denda(Peminjaman peminjaman, LocalDate tanggal) {
        if (tanggalKembali != null) return dendaTersimpan;
        return PERHITUNGAN.hitung(peminjaman.jatuhTempo(), tanggal);
    }
}
