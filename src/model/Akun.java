package model;

// KELAS INDUK (abstract) untuk akun. Tidak bisa dibuat langsung: harus lewat anak kelasnya, Admin atau Petugas.
// Inilah contoh INHERITANCE dan POLIMORFISME: kode lain cukup memanggil admin() tanpa peduli jenis akunnya.
public abstract class Akun {
    // private: nama hanya bisa dibaca lewat nama() (enkapsulasi).
    private final String nama;
    protected Akun(String nama) { this.nama = nama; }
    public String nama() { return nama; }
    // Method abstract: tiap anak kelas WAJIB mengisi sendiri (Admin = true, Petugas = false).
    public abstract boolean admin();
    public String peran() { return admin() ? "Admin" : "Petugas"; }

    // Membuat akun baru dengan peran sebaliknya. Admin menjadi Petugas, Petugas menjadi Admin.
    public Akun gantiPeran() {
        return admin() ? new Petugas(nama) : new Admin(nama);
    }
}
