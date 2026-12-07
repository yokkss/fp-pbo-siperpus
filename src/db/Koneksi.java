package db;

import exception.DataAksesException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {
    private static final Path FILE = Path.of("database.local.properties");
    private final String url;
    private final Properties akses = new Properties();

    public Koneksi() {
        Properties pengaturan = new Properties();
        // Kredensial dibaca dari file lokal yang diabaikan Git.
        try (Reader pembaca = Files.newBufferedReader(FILE)) {
            pengaturan.load(pembaca);
        } catch (IOException | IllegalArgumentException masalah) {
            throw new DataAksesException("Periksa isi database.local.properties.");
        }

        url = pengaturan.getProperty("url", "").strip();
        String user = pengaturan.getProperty("user", "").strip();
        String password = pengaturan.getProperty("password", "");
        if (!url.startsWith("jdbc:mysql://") || user.isBlank() || password.isEmpty()) {
            throw new DataAksesException("Isi url, user, dan password MySQL di database.local.properties.");
        }
        akses.setProperty("user", user);
        akses.setProperty("password", password);
        akses.setProperty("connectTimeout", "5000");
        akses.setProperty("socketTimeout", "5000");
    }

    public Connection buka() throws SQLException {
        return DriverManager.getConnection(url, akses);
    }
}
