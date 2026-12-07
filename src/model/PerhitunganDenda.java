package model;

import java.time.LocalDate;

// Aturan menghitung denda satu buku. Aturan lain, misalnya denda tetap, cukup menjadi implementasi baru.
public interface PerhitunganDenda {
    long hitung(LocalDate jatuhTempo, LocalDate tanggalKembali);
}
