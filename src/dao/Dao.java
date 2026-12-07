package dao;

import java.util.List;
import java.util.Optional;

// Interface generik untuk kelas penyimpan data.
// T adalah tipe data dan ID adalah tipe pengenalnya. Pada Dao<Buku, String>, ISBN menjadi ID.
public interface Dao<T, ID> {
    List<T> semua();
    Optional<T> cari(ID id);
    void tambah(T data);
    void ganti(T lama, T baru);
    void hapus(T data);
}
