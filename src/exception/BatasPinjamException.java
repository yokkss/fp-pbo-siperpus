package exception;

// Dilempar saat peminjaman melewati batas buku dalam satu transaksi atau batas buku aktif anggota.
public class BatasPinjamException extends RuntimeException {
    private BatasPinjamException(String pesan) {
        super(pesan);
    }

    // Anggota memilih lebih dari batas buku dalam satu transaksi.
    public static BatasPinjamException satuTransaksi(String anggota, int dipilih, int batas) {
        return new BatasPinjamException("Anggota " + anggota + " memilih " + dipilih
                + " buku dalam satu transaksi, maksimal " + batas);
    }

    // Buku yang belum kembali ditambah pilihan baru akan melewati batas.
    public static BatasPinjamException bukuAktif(String anggota, int aktif, int batas) {
        return new BatasPinjamException("Anggota " + anggota + " masih meminjam " + aktif
                + " buku, maksimal " + batas);
    }
}
