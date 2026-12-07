package dao;

import exception.DataAksesException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class DaoMemori<T, ID> implements Dao<T, ID> {
    // Map dari ID ke data membuat cari(id) langsung. LinkedHashMap menjaga urutan tampil.
    // DAO MySQL mengisinya kembali saat menu dibuka.
    private final Map<ID, T> data = new LinkedHashMap<>();
    private final Function<T, ID> pengenal;

    // pengenal menentukan cara mengambil ID dari sebuah data, misalnya Buku::isbn.
    protected DaoMemori(Function<T, ID> pengenal) {
        this.pengenal = pengenal;
    }

    @Override
    public List<T> semua() {
        // Pemanggil mendapat salinan tak bisa diubah. Untuk menambah isinya, gunakan tambah().
        return List.copyOf(data.values());
    }

    @Override
    public Optional<T> cari(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    protected void kosongkan() { data.clear(); }

    @Override
    public void tambah(T nilai) {
        if (data.putIfAbsent(pengenal.apply(nilai), nilai) != null) {
            throw new DataAksesException("Data dengan pengenal yang sama sudah ada.");
        }
    }

    @Override
    public void ganti(T lama, T baru) {
        ID kunciLama = pengenal.apply(lama);
        ID kunciBaru = pengenal.apply(baru);
        if (!data.containsKey(kunciLama)) throw new DataAksesException("Data yang akan diubah tidak ditemukan.");
        if (!kunciLama.equals(kunciBaru) && data.containsKey(kunciBaru)) {
            throw new DataAksesException("Data dengan pengenal yang sama sudah ada.");
        }
        // Bangun ulang agar pengganti menempati posisi yang sama.
        Map<ID, T> hasil = new LinkedHashMap<>();
        data.forEach((kunci, nilai) -> {
            if (kunci.equals(kunciLama)) hasil.put(kunciBaru, baru);
            else hasil.put(kunci, nilai);
        });
        data.clear();
        data.putAll(hasil);
    }

    @Override
    public void hapus(T nilai) {
        if (data.remove(pengenal.apply(nilai)) == null) {
            throw new DataAksesException("Data yang akan dihapus tidak ditemukan.");
        }
    }

    // Dipakai subclass yang mengubah isi objek langsung sehingga ID-nya ikut berubah.
    protected void susunUlangKunci() {
        List<T> isi = new ArrayList<>(data.values());
        data.clear();
        for (T nilai : isi) data.put(pengenal.apply(nilai), nilai);
    }
}
