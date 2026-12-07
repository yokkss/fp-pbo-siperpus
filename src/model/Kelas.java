package model;

import static util.Validasi.pastikan;

// Master data kelas anggota, misalnya "X IPA 1". Nama kelas menjadi pengenalnya dan tidak boleh kosong.
public class Kelas {
    // private: nama hanya bisa diubah lewat setNama() yang memeriksa isinya (enkapsulasi).
    private String nama;

    public Kelas(String nama) {
        setNama(nama);
    }

    public void setNama(String nama) {
        pastikan(nama != null && !nama.isBlank(), "Nama kelas tidak boleh kosong.");
        this.nama = nama.strip();
    }

    public String nama() { return nama; }

    // Dua kelas dianggap sama kalau namanya sama, supaya ComboBox bisa memilih kelas yang tepat.
    @Override
    public boolean equals(Object lain) {
        return lain instanceof Kelas kelas && kelas.nama.equals(nama);
    }

    @Override
    public int hashCode() { return nama.hashCode(); }

    // Teks yang tampil di daftar dan ComboBox.
    @Override
    public String toString() { return nama; }
}
