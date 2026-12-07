package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Satu transaksi peminjaman (header). Bukunya ada di daftar detail, satu baris per eksemplar.
public class Peminjaman {
    // Aturan bisnis: lama pinjam 3 hari. Lewat dari itu kena denda.
    public static final int DURASI_HARI = 3;
    // Batas buku dalam satu transaksi, sekaligus batas buku yang belum dikembalikan oleh satu anggota.
    public static final int BATAS_BUKU = 3;
    // final = nilainya tidak bisa diganti setelah objek dibuat.
    public final int id;
    public final Anggota anggota;
    public final LocalDate tanggalPinjam;
    private final LocalDate jatuhTempo;
    // daftarDetail bisa diisi dari dalam kelas ini. detail adalah versi yang hanya bisa dibaca dari luar.
    private final List<DetailPeminjaman> daftarDetail = new ArrayList<>();
    public final List<DetailPeminjaman> detail = Collections.unmodifiableList(daftarDetail);

    public Peminjaman(int id, Anggota anggota, LocalDate tanggalPinjam, LocalDate jatuhTempo) {
        this.id = id;
        this.anggota = anggota;
        this.tanggalPinjam = tanggalPinjam;
        this.jatuhTempo = jatuhTempo;
    }

    public void tambahDetail(DetailPeminjaman baris) { daftarDetail.add(baris); }
    public LocalDate jatuhTempo() { return jatuhTempo; }
}
