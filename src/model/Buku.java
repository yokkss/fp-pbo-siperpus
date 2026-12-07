package model;

import static util.Validasi.pastikan;

// Satu objek Buku mewakili satu judul. stok menyimpan total eksemplarnya.
// Semua atribut private. Setiap perubahan lewat setter atau ubah() yang memeriksa nilainya lebih dulu.
public class Buku {
    private String isbn;
    private String judul;
    private String penulis;
    private String kategori;
    // Penerbit adalah objek dari master data Penerbit (hubungan has-a).
    private Penerbit penerbit;
    private int stok;

    public Buku(String isbn, String judul, String penulis, String kategori, Penerbit penerbit, int stok) {
        ubah(isbn, judul, penulis, kategori, penerbit, stok);
    }

    // Semua nilai diperiksa dulu, baru disimpan. Jika ada yang salah, objek tetap seperti semula.
    public void ubah(String isbn, String judul, String penulis, String kategori, Penerbit penerbit, int stok) {
        wajibIsi(isbn, "ISBN");
        wajibIsi(judul, "Judul buku");
        wajibIsi(penulis, "Penulis");
        wajibIsi(kategori, "Kategori");
        pastikan(penerbit != null, "Pilih penerbit buku.");
        periksaStok(stok);
        this.isbn = isbn;
        this.judul = judul;
        this.penulis = penulis;
        this.kategori = kategori;
        this.penerbit = penerbit;
        this.stok = stok;
    }

    public void setJudul(String judul) {
        wajibIsi(judul, "Judul buku");
        this.judul = judul;
    }

    public void setStok(int stok) {
        periksaStok(stok);
        this.stok = stok;
    }

    private static void wajibIsi(String nilai, String nama) {
        pastikan(nilai != null && !nilai.isBlank(), nama + " tidak boleh kosong.");
    }

    private static void periksaStok(int stok) {
        pastikan(stok >= 0, "Stok tidak boleh negatif.");
    }

    // Method berikut memberi akses baca ke atribut yang dideklarasikan private.
    public String isbn() { return isbn; }
    public String judul() { return judul; }
    public String penulis() { return penulis; }
    public String kategori() { return kategori; }
    public Penerbit penerbit() { return penerbit; }
    public int stok() { return stok; }

    // Daftar pilihan mencetak objek Buku, lalu toString() menampilkan judulnya.
    @Override
    public String toString() { return judul; }
}
