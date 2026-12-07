package model;

public class Admin extends Akun {
    public Admin(String nama) {
        super(nama);
    }

    // Form memanggil admin() untuk menentukan apakah menu Kelola pengguna ditampilkan.
    @Override
    public boolean admin() { return true; }
}
