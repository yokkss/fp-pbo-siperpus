import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Siperpus {
    private static final String VERSI_FX = "26.0.1";
    private static final Path FOLDER_FX = Path.of("lib", "javafx");
    private static final Path DRIVER_MYSQL = Path.of("lib", "mysql-connector-j-9.7.0.jar");

    public static void main(String[] args) {
        if (!Files.isRegularFile(Path.of("src", "view", "SiperpusDesktop.java"))) {
            System.err.println("Jalankan java Siperpus.java dari folder FP non swing.");
            System.exit(1);
        }

        try {
            String java = Path.of(System.getProperty("java.home"), "bin", "java.exe").toString();
            if (args.length == 1 && args[0].equals("--siapkan-mysql")) {
                siapkanDriverMySql();
                Process pengaturan = new ProcessBuilder(java, "--class-path", DRIVER_MYSQL.toString(),
                        "src/setup/SiapkanMySql.java").inheritIO().start();
                System.exit(pengaturan.waitFor());
            }

            siapkanJavaFX();
            if (!Files.isRegularFile(Path.of("database.local.properties"))) {
                System.err.println("Siapkan database dulu dengan java Siperpus.java --siapkan-mysql");
                System.exit(1);
            }
            siapkanDriverMySql();
            // Jalankan aplikasi desktop dengan lokasi JavaFX yang sudah disiapkan.
            Process aplikasi = new ProcessBuilder(java, "--enable-native-access=javafx.graphics",
                    "--module-path", FOLDER_FX.toString(), "--add-modules", "javafx.controls",
                    "--class-path", DRIVER_MYSQL.toString(),
                    "src/view/SiperpusDesktop.java").inheritIO().start();
            System.exit(aplikasi.waitFor());
        } catch (IOException masalah) {
            System.err.println("SIPERPUS gagal dibuka: " + masalah.getMessage());
            System.exit(1);
        } catch (InterruptedException masalah) {
            Thread.currentThread().interrupt();
            System.exit(1);
        }
    }

    private static void siapkanDriverMySql() throws IOException {
        unduhJikaPerlu("https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/9.7.0/"
                + DRIVER_MYSQL.getFileName(), DRIVER_MYSQL);
    }

    private static void siapkanJavaFX() throws IOException {
        String[] modul = {"base", "graphics", "controls"};
        for (String nama : modul) {
            String paket = "javafx-" + nama;
            String namaFile = paket + "-" + VERSI_FX + "-win.jar";
            unduhJikaPerlu("https://repo.maven.apache.org/maven2/org/openjfx/"
                    + paket + "/" + VERSI_FX + "/" + namaFile, FOLDER_FX.resolve(namaFile));
        }
    }

    private static void unduhJikaPerlu(String alamat, Path tujuan) throws IOException {
        if (Files.isRegularFile(tujuan)) return;
        Files.createDirectories(tujuan.getParent());
        System.out.println("Mengunduh " + tujuan.getFileName() + "...");
        URLConnection koneksi = URI.create(alamat).toURL().openConnection();
        koneksi.setConnectTimeout(10_000);
        koneksi.setReadTimeout(30_000);

        // Pindahkan ke nama .jar setelah unduhan selesai agar file separuh jadi tidak dipakai.
        Path sementara = Files.createTempFile(tujuan.getParent(), "unduhan-", ".part");
        try {
            try (InputStream isi = koneksi.getInputStream()) {
                Files.copy(isi, sementara, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(sementara, tujuan, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(sementara);
        }
    }
}
