package model;

import static util.Validasi.pastikan;

// Satu objek Anggota mewakili peminjam yang dipilih petugas saat membuat transaksi.
public class Anggota {
    private String nomor;
    private String nama;
    private String kontak;
    // Kelas adalah objek dari master data Kelas (hubungan has-a).
    private Kelas kelas;

    public Anggota(String nomor, String nama, String kontak, Kelas kelas) {
        ubah(nomor, nama, kontak, kelas);
    }

    public void ubah(String nomor, String nama, String kontak, Kelas kelas) {
        pastikan(kelas != null, "Pilih kelas anggota.");
        this.nomor = nomor;
        this.nama = nama;
        this.kontak = kontak;
        this.kelas = kelas;
    }

    public String nomor() { return nomor; }
    public String nama() { return nama; }
    public String kontak() { return kontak; }
    public Kelas kelas() { return kelas; }

    // toString() menentukan teks yang ditampilkan saat objek anggota dicetak.
    @Override
    public String toString() { return nomor + " · " + nama + " · " + kelas.nama(); }
}
