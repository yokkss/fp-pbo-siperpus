package exception;

// Dilempar saat tanggal pinjam atau tanggal kembali melanggar aturan perpustakaan.
public class TanggalTidakValidException extends RuntimeException {
    public TanggalTidakValidException(String pesan) {
        super(pesan);
    }
}
