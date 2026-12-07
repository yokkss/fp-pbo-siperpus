package view;

import app.DataPerpustakaan;
import exception.DataAksesException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Akun;
import model.Buku;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class SiperpusDesktop extends Application {
    private static final String CSS = Path.of("src", "view", "siperpus.css").toUri().toString();

    DataPerpustakaan data;
    private final BorderPane jendela = new BorderPane();
    private Stage panggung;
    private Akun pengguna;
    private MenuData menuData;
    private MenuTransaksi transaksi;

    public static void main(String[] args) {
        launch(args);
    }

    // JavaFX memanggil start() setelah siap membuka jendela.
    @Override
    public void start(Stage panggung) {
        this.panggung = panggung;
        try {
            data = new DataPerpustakaan();
            data.muat();
        } catch (DataAksesException masalah) {
            tampilkan("MySQL belum siap", masalah.getMessage());
            javafx.application.Platform.exit();
            return;
        }
        menuData = new MenuData(this);
        transaksi = new MenuTransaksi(this);
        panggung.setTitle("SIPERPUS · Perpustakaan");
        panggung.setMinWidth(770);
        panggung.setMinHeight(500);
        Scene layar = new Scene(jendela, 1000, 620);
        layar.getStylesheets().add(CSS);
        panggung.setScene(layar);
        tampilkanKatalog();
        panggung.show();
    }

    private void navigasi(String aktif) {
        VBox menu = new VBox();
        menu.getStyleClass().add("menu-samping");
        Label merek = new Label("SIPERPUS");
        merek.getStyleClass().add("merek");
        Label peran = new Label(pengguna == null ? "Katalog publik" : pengguna.peran() + " · " + pengguna.nama());
        peran.getStyleClass().add("peran");
        menu.getChildren().addAll(merek, peran, new Region());
        if (pengguna == null) {
            tambahMenu(menu, aktif, "Katalog buku", this::katalog);
            tambahMenu(menu, aktif, "Login administrator", this::login);
        } else {
            tambahMenu(menu, aktif, "Dashboard", transaksi::dashboard);
            tambahMenu(menu, aktif, "Data buku", this::katalog);
            tambahMenu(menu, aktif, "Data anggota", menuData::anggota);
            tambahMenu(menu, aktif, "Peminjaman", transaksi::peminjaman);
            tambahMenu(menu, aktif, "Pengembalian", transaksi::pengembalian);
            tambahMenu(menu, aktif, "Laporan", transaksi::laporan);
            if (admin()) {
                tambahMenu(menu, aktif, "Kategori", menuData::kategori);
                tambahMenu(menu, aktif, "Kelas", menuData::kelas);
                tambahMenu(menu, aktif, "Penerbit", menuData::penerbit);
                tambahMenu(menu, aktif, "Kelola pengguna", menuData::akun);
            }
            Region ruang = new Region();
            VBox.setVgrow(ruang, Priority.ALWAYS);
            menu.getChildren().add(ruang);
            tambahMenu(menu, aktif, "Logout", () -> {
                pengguna = null;
                katalog();
            });
        }
        jendela.setLeft(menu);
    }

    private void tambahMenu(VBox menu, String aktif, String nama, Runnable tindakan) {
        Button tombol = tombol(nama, tindakan);
        tombol.setMaxWidth(Double.MAX_VALUE);
        if (nama.equals(aktif)) tombol.getStyleClass().add("menu-aktif");
        menu.getChildren().add(tombol);
    }

    void halaman(String judul, Node isi) {
        navigasi(judul);
        Label nama = new Label(judul);
        nama.getStyleClass().add("judul-halaman");
        VBox konten = new VBox(nama);
        konten.getChildren().add(isi);
        VBox.setVgrow(isi, Priority.ALWAYS);
        konten.getStyleClass().add("konten");
        jendela.setCenter(konten);
    }

    // Jalan pintas dari Dashboard untuk mendaftarkan anggota baru. Admin dan Petugas boleh memakainya.
    void tambahAnggota() {
        menuData.simpanAnggota(null);
    }

    boolean admin() {
        return pengguna != null && pengguna.admin();
    }

    boolean akunSendiri(Akun akun) {
        return pengguna != null && pengguna.nama().equalsIgnoreCase(akun.nama());
    }

    private void login() {
        TextField nama = new TextField();
        PasswordField password = new PasswordField();
        if (!formulir("Login administrator", null,
                new String[]{"Username", "Password"}, nama, password)) return;

        pengguna = data.akun.login(nama.getText().strip(), password.getText().toCharArray());
        transaksi.dashboard();
    }

    void katalog() {
        data.muat();
        tampilkanKatalog();
    }

    private void tampilkanKatalog() {
        TextField cari = new TextField();
        cari.setPromptText("Cari judul, penulis, atau kategori");
        ListView<Buku> daftar = new ListView<>();
        daftar.setPlaceholder(new Label("Tidak ada buku yang cocok."));
        daftar.setCellFactory(tabel -> new ListCell<>() {
            @Override
            protected void updateItem(Buku buku, boolean kosong) {
                super.updateItem(buku, kosong);
                if (kosong || buku == null) {
                    setText(null);
                    return;
                }
                String stok = data.transaksi.tersedia(buku) + " tersedia";
                setText(buku.judul() + "  |  " + stok + "\n" + buku.penulis() + " · " + buku.kategori()
                        + " · " + buku.penerbit().nama());
            }
        });
        isiKatalog(daftar, "");
        cari.textProperty().addListener((nilai, lama, baru) -> isiKatalog(daftar, baru));

        HBox aksi = new HBox(8, tombol("Detail buku", () -> detailBuku(pilihan(daftar))));
        // Admin dan Petugas (pengguna yang sudah login) boleh menambah, mengubah, dan menghapus buku.
        // Katalog publik tanpa login hanya punya tombol Detail buku.
        if (pengguna != null) {
            aksi.getChildren().addAll(tombol("Tambah buku", () -> menuData.simpanBuku(null)),
                    tombol("Ubah", () -> menuData.simpanBuku(pilihan(daftar))),
                    tombol("Hapus", () -> menuData.hapusBuku(pilihan(daftar))));
        }
        VBox isi = new VBox(12, cari, daftar, aksi);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        halaman(pengguna == null ? "Katalog buku" : "Data buku", isi);
    }

    private void isiKatalog(ListView<Buku> daftar, String teks) {
        String kata = teks.strip().toLowerCase(Locale.ROOT);
        daftar.getItems().clear();
        for (Buku buku : data.buku.semua()) {
            if (buku.judul().toLowerCase(Locale.ROOT).contains(kata)
                    || buku.penulis().toLowerCase(Locale.ROOT).contains(kata)
                    || buku.kategori().toLowerCase(Locale.ROOT).contains(kata)
                    || buku.penerbit().nama().toLowerCase(Locale.ROOT).contains(kata)) {
                daftar.getItems().add(buku);
            }
        }
    }

    private void detailBuku(Buku buku) {
        tampilkan(buku.judul(), buku.penulis() + " · " + buku.kategori() + "\nPenerbit: " + buku.penerbit().nama()
                + " (" + buku.penerbit().kota() + ")\nISBN " + buku.isbn()
                + "\nTotal: " + buku.stok() + " | Dipinjam: " + data.transaksi.jumlahDipinjam(buku)
                + " | Tersedia: " + data.transaksi.tersedia(buku));
    }

    Button tombol(String nama, Runnable tindakan) {
        Button tombol = new Button(nama);
        tombol.setOnAction(event -> {
            try {
                tindakan.run();
            } catch (IllegalArgumentException | DataAksesException masalah) {
                tampilkan("Periksa isian", masalah.getMessage());
            }
        });
        return tombol;
    }

    <T> T pilihan(ListView<T> daftar) {
        T dipilih = daftar.getSelectionModel().getSelectedItem();
        if (dipilih == null) throw new IllegalArgumentException("Pilih satu baris dulu.");
        return dipilih;
    }

    <T> ComboBox<T> kotakPilihan(List<T> data) {
        ComboBox<T> pilihan = new ComboBox<>();
        pilihan.getItems().addAll(data);
        pilihan.setMaxWidth(Double.MAX_VALUE);
        return pilihan;
    }

    boolean formulir(String judul, String petunjuk, String[] label, Control... isian) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(panggung);
        dialog.getDialogPane().getStylesheets().add(CSS);
        dialog.setTitle(judul);
        dialog.setHeaderText(petunjuk);
        GridPane kolom = new GridPane();
        kolom.setPadding(new Insets(12));
        kolom.setHgap(16);
        kolom.setVgap(10);
        for (int i = 0; i < label.length; i++) {
            Label nama = new Label(label[i]);
            nama.setLabelFor(isian[i]);
            kolom.addRow(i, nama, isian[i]);
        }
        dialog.getDialogPane().setContent(kolom);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        return dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    boolean konfirmasi(String pesan) {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        dialog.initOwner(panggung);
        dialog.getDialogPane().getStylesheets().add(CSS);
        dialog.setHeaderText(null);
        return dialog.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    void tampilkan(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION, pesan);
        dialog.initOwner(panggung);
        dialog.getDialogPane().getStylesheets().add(CSS);
        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.showAndWait();
    }

    // Dialog merah untuk peminjaman atau pengembalian yang ditolak aturan perpustakaan.
    void galat(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.ERROR, pesan);
        dialog.initOwner(panggung);
        dialog.getDialogPane().getStylesheets().add(CSS);
        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.showAndWait();
    }

    String wajib(TextInputControl kolom) {
        String teks = kolom.getText().strip();
        if (teks.isEmpty()) throw new IllegalArgumentException("Lengkapi semua isian.");
        return teks;
    }
}
