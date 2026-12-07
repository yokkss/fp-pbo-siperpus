package exception;

// Dilempar saat eksemplar yang tersedia tidak cukup untuk jumlah buku yang dipilih.
// extends RuntimeException = unchecked, jadi tidak perlu 'throws' di setiap method yang dilewati.
public class StokTidakCukupException extends RuntimeException {
    private final String judul;
    private final int tersisa;

    public StokTidakCukupException(String judul, int tersisa) {
        super("Stok buku " + judul + " tidak cukup: tersisa " + tersisa);
        this.judul = judul;
        this.tersisa = tersisa;
    }

    public String judul() { return judul; }
    public int tersisa() { return tersisa; }
}
