package dao;

import exception.DataAksesException;
import model.Buku;

// BukuDao mewarisi semua(), cari(), tambah(), ganti(), dan hapus() untuk objek Buku dengan ISBN sebagai ID.
public class BukuDao extends DaoMemori<Buku, String> {
    public BukuDao() {
        super(Buku::isbn);
    }

    @Override
    public void ganti(Buku lama, Buku baru) {
        pastikanAda(lama);
        // Detail peminjaman masih menunjuk ke objek buku yang lama.
        lama.ubah(baru.isbn(), baru.judul(), baru.penulis(), baru.kategori(), baru.penerbit(), baru.stok());
        // ISBN bisa ikut berubah, jadi kunci Map disusun ulang.
        susunUlangKunci();
    }

    protected void pastikanAda(Buku buku) {
        if (cari(buku.isbn()).filter(ada -> ada == buku).isEmpty()) {
            throw new DataAksesException("Buku tidak ditemukan dalam katalog.");
        }
    }

    public boolean isbnTerpakai(String isbn, Buku sedangDiubah) {
        // Saat mengedit buku, ISBN miliknya sendiri boleh tetap dipakai.
        // Hasilnya true jika ada buku lain dengan ISBN yang sama.
        return cari(isbn).filter(ada -> ada != sedangDiubah).isPresent();
    }
}
