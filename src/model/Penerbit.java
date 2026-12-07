package model;

import static util.Validasi.pastikan;

// Master data penerbit buku: nama dan kota. Keduanya tidak boleh kosong.
public class Penerbit {
    private String nama;
    private String kota;

    public Penerbit(String nama, String kota) {
        ubah(nama, kota);
    }

    // Kedua nilai diperiksa dulu, baru disimpan. Jika ada yang salah, objek tetap seperti semula.
    public void ubah(String nama, String kota) {
        pastikan(nama != null && !nama.isBlank(), "Nama penerbit tidak boleh kosong.");
        pastikan(kota != null && !kota.isBlank(), "Kota penerbit tidak boleh kosong.");
        this.nama = nama.strip();
        this.kota = kota.strip();
    }

    public String nama() { return nama; }
    public String kota() { return kota; }

    // Nama penerbit unik di database, jadi nama cukup untuk membandingkan.
    @Override
    public boolean equals(Object lain) {
        return lain instanceof Penerbit penerbit && penerbit.nama.equals(nama);
    }

    @Override
    public int hashCode() { return nama.hashCode(); }

    @Override
    public String toString() { return nama + " · " + kota; }
}
