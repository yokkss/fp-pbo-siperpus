package setup;

import java.io.*;
import java.nio.file.*;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
import db.Koneksi;

public class SiapkanMySql {
    private static final Path KONFIGURASI = Path.of("database.local.properties");
    private static final String USER = "siperpus_app";
    private static final String AKUN = "'siperpus_app'@'127.0.0.1'";
    private static final String SERVER = "jdbc:mysql://127.0.0.1:3306/";
    private static final String OPSI = "?sslMode=REQUIRED&connectTimeout=5000&socketTimeout=10000";

    public static void main(String[] args) {
        Console terminal = System.console();
        if (terminal == null) {
            System.err.println("Jalankan perintah ini di terminal agar password dapat diketik secara pribadi.");
            System.exit(1);
        }
        char[] root = terminal.readPassword("Password root MySQL: ");
        if (root == null) return;
        try (Connection admin = DriverManager.getConnection(SERVER + OPSI, "root", new String(root))) {
            boolean lama = Files.exists(KONFIGURASI);
            if (lama) {
                try (Connection app = new Koneksi().buka()) {
                    if (!nilai(app, "SELECT CURRENT_USER()").equals("siperpus_app@127.0.0.1") ||
                            !"siperpus".equals(app.getCatalog()) ||
                            !nilai(app, "SELECT @@server_uuid").equals(nilai(admin, "SELECT @@server_uuid"))) {
                        throw new IOException("Konfigurasi menunjuk akun atau server lain. Periksa konfigurasi lokal.");
                    }
                }
            }
            siapkanTabel(admin);
            if (!lama) buatKoneksi(admin);
            skrip(admin, "izin-aplikasi.sql");
            if (nilai(admin, "SELECT COUNT(*) FROM akun WHERE peran='Admin'").equals("0")) {
                char[] sandi = terminal.readPassword("Buat password login SIPERPUS untuk admin (minimal 8 karakter): ");
                if (sandi == null) return;
                try {
                    if (sandi.length < 8 || new String(sandi).isBlank()) throw new IOException("Gunakan minimal 8 karakter. Jalankan persiapan lagi.");
                    try (PreparedStatement p = admin.prepareStatement(
                            "INSERT INTO akun (username,sandi,peran) VALUES ('admin',?,'Admin')")) {
                        p.setString(1, new String(sandi));
                        p.executeUpdate();
                    }
                } finally {
                    Arrays.fill(sandi, '\0');
                }
            }
            System.out.println("Integrasi siap. Jalankan java Siperpus.java dan masuk sebagai admin.");
        } catch (SQLException | IOException | RuntimeException masalah) {
            if (masalah instanceof SQLException sql) {
                System.err.println("Persiapan gagal (MySQL " + sql.getErrorCode() + "). Periksa login root, akun aplikasi, dan izin.");
            } else {
                System.err.println(masalah.getMessage());
            }
            System.exit(1);
        } finally {
            Arrays.fill(root, '\0');
        }
    }

    static void siapkanTabel(Connection admin) throws SQLException, IOException {
        boolean baru = nilai(admin, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='siperpus' AND table_name='buku'").equals("0");
        // Skema memakai IF NOT EXISTS, jadi database lama hanya ditambah tabel yang belum ada.
        skrip(admin, "siperpus.sql");
        admin.setCatalog("siperpus");
        tambahKolomBaru(admin);
        // Data contoh hanya diisi saat database pertama kali dibuat, supaya data yang sudah dihapus tidak muncul lagi.
        if (baru) skrip(admin, "data-contoh.sql");
    }

    // Database lama belum punya kolom anggota.kelas_id dan buku.penerbit_id. Tabel kelas dan penerbit sudah dibuat
    // oleh siperpus.sql. Di sini data lama diberi nilai default ("Belum ada kelas" dan "Tidak diketahui"),
    // lalu kolomnya diwajibkan dan dihubungkan dengan FOREIGN KEY. Database baru sudah punya kolomnya, jadi dilewati.
    private static void tambahKolomBaru(Connection admin) throws SQLException {
        if (kolomBelumAda(admin, "anggota", "kelas_id")) {
            try (Statement p = admin.createStatement()) {
                p.execute("INSERT IGNORE INTO kelas (nama) VALUES ('Belum ada kelas')");
                p.execute("ALTER TABLE anggota ADD COLUMN kelas_id INT NULL");
                p.execute("UPDATE anggota SET kelas_id = (SELECT id FROM kelas WHERE nama = 'Belum ada kelas')");
                p.execute("ALTER TABLE anggota MODIFY kelas_id INT NOT NULL, "
                        + "ADD FOREIGN KEY (kelas_id) REFERENCES kelas(id)");
            }
            System.out.println("Tabel anggota diperbarui: kolom kelas_id ditambahkan, anggota lama masuk kelas \"Belum ada kelas\".");
        }
        if (kolomBelumAda(admin, "buku", "penerbit_id")) {
            try (Statement p = admin.createStatement()) {
                p.execute("INSERT IGNORE INTO penerbit (nama, kota) VALUES ('Tidak diketahui', '-')");
                p.execute("ALTER TABLE buku ADD COLUMN penerbit_id INT NULL");
                p.execute("UPDATE buku SET penerbit_id = (SELECT id FROM penerbit WHERE nama = 'Tidak diketahui')");
                p.execute("ALTER TABLE buku MODIFY penerbit_id INT NOT NULL, "
                        + "ADD FOREIGN KEY (penerbit_id) REFERENCES penerbit(id)");
            }
            System.out.println("Tabel buku diperbarui: kolom penerbit_id ditambahkan, buku lama memakai penerbit \"Tidak diketahui\".");
        }
    }

    private static boolean kolomBelumAda(Connection admin, String tabel, String kolom) throws SQLException {
        return nilai(admin, "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='siperpus' "
                + "AND table_name='" + tabel + "' AND column_name='" + kolom + "'").equals("0");
    }

    static void skrip(Connection admin, String nama) throws SQLException, IOException {
        StringBuilder sql = new StringBuilder();
        for (String baris : Files.readAllLines(Path.of("sql", nama))) {
            if (!baris.stripLeading().startsWith("--")) sql.append(baris).append('\n');
        }
        try (Statement p = admin.createStatement()) {
            for (String perintah : sql.toString().split(";")) {
                if (!perintah.isBlank()) p.execute(perintah);
            }
        }
    }

    private static String nilai(Connection db, String sql) throws SQLException {
        try (Statement p = db.createStatement(); ResultSet r = p.executeQuery(sql)) {
            r.next();
            return r.getString(1);
        }
    }

    private static void buatKoneksi(Connection admin) throws SQLException, IOException {
        byte[] acak = new byte[24];
        new SecureRandom().nextBytes(acak);
        String sandi = "S!1a-" + Base64.getUrlEncoder().withoutPadding().encodeToString(acak);
        try (Statement p = admin.createStatement()) {
            p.execute("CREATE USER " + AKUN + " IDENTIFIED BY '" + sandi + "' REQUIRE SSL");
            try {
                simpan(KONFIGURASI, SERVER + "siperpus" + OPSI, sandi);
            } catch (IOException gagal) {
                p.execute("DROP USER " + AKUN);
                throw gagal;
            }
        }
    }

    private static void simpan(Path konfigurasi, String url, String sandi) throws IOException {
        Properties isi = new Properties();
        isi.setProperty("url", url);
        isi.setProperty("user", USER);
        isi.setProperty("password", sandi);
        Path sementara = Files.createTempFile(konfigurasi.toAbsolutePath().getParent(), "database.local.", ".part");
        try {
            try (Writer penulis = Files.newBufferedWriter(sementara)) {
                isi.store(penulis, "Konfigurasi lokal SIPERPUS");
            }
            Files.move(sementara, konfigurasi);
        } finally {
            Files.deleteIfExists(sementara);
        }
    }
}
