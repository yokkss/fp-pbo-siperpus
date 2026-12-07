package db;

import exception.DataAksesException;
import java.sql.*;

// Helper kecil agar DAO tidak mengulang kode JDBC yang sama.
public final class Sql {
    private Sql() {}

    // Semua nilai dikirim lewat tanda tanya (?), bukan digabung ke teks SQL.
    public static PreparedStatement perintah(Connection db, String sql, Object... nilai) throws SQLException {
        PreparedStatement p = db.prepareStatement(sql);
        for (int i = 0; i < nilai.length; i++) p.setObject(i + 1, nilai[i]);
        return p;
    }

    // INSERT, UPDATE, atau DELETE. Hasilnya jumlah baris yang berubah.
    public static int ubah(Connection db, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement p = perintah(db, sql, nilai)) {
            return p.executeUpdate();
        }
    }

    // SELECT yang hasilnya satu angka, misalnya COUNT(*) atau stok. Tanpa baris berarti 0.
    public static int angka(Connection db, String sql, Object... nilai) throws SQLException {
        try (PreparedStatement p = perintah(db, sql, nilai); ResultSet r = p.executeQuery()) {
            return r.next() ? r.getInt(1) : 0;
        }
    }

    // Perubahan harus mengenai tepat satu baris. Jika tidak, datanya sudah berubah atau tidak ada.
    public static void satu(int jumlah) {
        if (jumlah != 1) throw new DataAksesException("Data sudah berubah. Buka lagi menu ini dan pilih ulang.");
    }

    // Ubah kode kesalahan MySQL menjadi pesan yang mudah dibaca pengguna.
    public static DataAksesException pesan(SQLException e) {
        String pesan = switch (e.getErrorCode()) {
            case 1062 -> "Nomor, ISBN, atau nama tersebut sudah terdaftar.";
            case 1451 -> "Data masih digunakan oleh buku atau riwayat peminjaman.";
            case 1048, 1452 -> "Data terkait tidak ditemukan. Buka kembali menunya.";
            case 1044, 1045, 1049, 1142, 1143, 1146 -> "Periksa koneksi dan jalankan java Siperpus.java --siapkan-mysql dari terminal.";
            default -> "Periksa koneksi ke MySQL lalu buka kembali menunya.";
        };
        return new DataAksesException(pesan + " (MySQL " + e.getErrorCode() + ")");
    }
}
