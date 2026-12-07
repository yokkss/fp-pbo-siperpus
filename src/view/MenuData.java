package view;

import app.DataPerpustakaan;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import dao.AkunDaoMySql;
import model.Akun;
import model.Anggota;
import model.Buku;
import model.DetailPeminjaman;
import model.Kelas;
import model.Peminjaman;
import model.Penerbit;
import model.Petugas;

import java.util.Locale;

class MenuData {
    private final SiperpusDesktop aplikasi;
    private final DataPerpustakaan data;

    MenuData(SiperpusDesktop aplikasi) {
        this.aplikasi = aplikasi;
        data = aplikasi.data;
    }

    void simpanBuku(Buku buku) {
        TextField isbn = new TextField();
        TextField judul = new TextField();
        TextField penulis = new TextField();
        TextField stok = new TextField("1");
        ComboBox<String> kategori = aplikasi.kotakPilihan(data.kategori.semua());
        ComboBox<Penerbit> penerbit = aplikasi.kotakPilihan(data.penerbit.semua());
        if (buku != null) {
            isbn.setText(buku.isbn());
            judul.setText(buku.judul());
            penulis.setText(buku.penulis());
            stok.setText(String.valueOf(buku.stok()));
            kategori.setValue(buku.kategori());
            penerbit.setValue(buku.penerbit());
        }
        if (!aplikasi.formulir("Data buku", null,
                new String[]{"ISBN", "Judul", "Penulis", "Kategori", "Penerbit", "Total eksemplar"},
                isbn, judul, penulis, kategori, penerbit, stok)) return;

        String kode = aplikasi.wajib(isbn);
        String nama = aplikasi.wajib(judul);
        String pengarang = aplikasi.wajib(penulis);
        String jenis = kategori.getValue();
        if (jenis == null) throw new IllegalArgumentException("Pilih kategori buku.");
        if (penerbit.getValue() == null) throw new IllegalArgumentException("Pilih penerbit buku.");
        if (data.buku.isbnTerpakai(kode, buku)) throw new IllegalArgumentException("ISBN sudah terdaftar.");

        int jumlah;
        try {
            jumlah = Integer.parseInt(stok.getText().strip());
        } catch (NumberFormatException masalah) {
            throw new IllegalArgumentException("Isi total eksemplar dengan angka bulat.");
        }
        int minimum = buku == null ? 0 : data.transaksi.jumlahDipinjam(buku);
        if (jumlah < minimum) throw new IllegalArgumentException("Total eksemplar minimal " + minimum + ".");

        Buku baru = new Buku(kode, nama, pengarang, jenis, penerbit.getValue(), jumlah);
        if (buku == null) data.buku.tambah(baru);
        else data.buku.ganti(buku, baru);
        aplikasi.katalog();
    }

    void hapusBuku(Buku buku) {
        for (Peminjaman pinjaman : data.pinjaman.semua()) {
            for (DetailPeminjaman detail : pinjaman.detail) {
                if (detail.buku == buku) throw new IllegalArgumentException("Buku sudah tercatat dalam transaksi.");
            }
        }
        if (aplikasi.konfirmasi("Hapus buku " + buku.judul() + "?")) {
            data.buku.hapus(buku);
            aplikasi.katalog();
        }
    }

    void anggota() {
        data.muat();
        TextField cari = new TextField();
        cari.setPromptText("Cari nama atau nomor anggota");
        ListView<Anggota> daftar = new ListView<>();
        isiAnggota(daftar, "");
        cari.textProperty().addListener((nilai, lama, baru) -> isiAnggota(daftar, baru));

        HBox tombol = new HBox(8, aplikasi.tombol("Detail anggota", () -> {
            Anggota anggota = aplikasi.pilihan(daftar);
            aplikasi.tampilkan("Detail anggota", anggota + "\nKelas: " + anggota.kelas().nama()
                    + "\nKontak: " + anggota.kontak()
                    + "\nBuku aktif: " + data.transaksi.jumlahAktif(anggota));
        }));
        // Admin dan Petugas boleh mendaftarkan anggota baru. Mengubah dan menghapus hanya untuk Admin.
        tombol.getChildren().add(aplikasi.tombol("Tambah anggota", () -> simpanAnggota(null)));
        if (aplikasi.admin()) {
            tombol.getChildren().addAll(aplikasi.tombol("Ubah", () -> simpanAnggota(aplikasi.pilihan(daftar))),
                    aplikasi.tombol("Hapus", () -> hapusAnggota(aplikasi.pilihan(daftar))));
        }
        VBox isi = new VBox(12, cari, daftar, tombol);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Data anggota", isi);
    }

    private void isiAnggota(ListView<Anggota> daftar, String pencarian) {
        String kata = pencarian.strip().toLowerCase(Locale.ROOT);
        daftar.getItems().clear();
        for (Anggota anggota : data.anggota.semua()) {
            if (anggota.toString().toLowerCase(Locale.ROOT).contains(kata)) {
                daftar.getItems().add(anggota);
            }
        }
    }

    void simpanAnggota(Anggota anggota) {
        TextField nomor = new TextField(anggota == null ? "" : anggota.nomor());
        TextField nama = new TextField(anggota == null ? "" : anggota.nama());
        TextField kontak = new TextField(anggota == null ? "" : anggota.kontak());
        ComboBox<Kelas> kelas = aplikasi.kotakPilihan(data.kelas.semua());
        if (anggota != null) kelas.setValue(anggota.kelas());
        if (!aplikasi.formulir("Data anggota", null, new String[]{"Nomor", "Nama", "Kontak", "Kelas"},
                nomor, nama, kontak, kelas)) return;
        String id = aplikasi.wajib(nomor);
        String namaAnggota = aplikasi.wajib(nama);
        String telepon = aplikasi.wajib(kontak);
        if (kelas.getValue() == null) throw new IllegalArgumentException("Pilih kelas anggota.");
        for (Anggota lain : data.anggota.semua()) {
            if (lain != anggota && lain.nomor().equalsIgnoreCase(id)) {
                throw new IllegalArgumentException("Nomor anggota sudah digunakan.");
            }
        }
        if (anggota == null) data.anggota.tambah(new Anggota(id, namaAnggota, telepon, kelas.getValue()));
        else data.anggota.ganti(anggota, new Anggota(id, namaAnggota, telepon, kelas.getValue()));
        anggota();
    }

    private void hapusAnggota(Anggota anggota) {
        for (Peminjaman pinjaman : data.pinjaman.semua()) {
            if (pinjaman.anggota == anggota) throw new IllegalArgumentException("Anggota punya riwayat peminjaman.");
        }
        if (aplikasi.konfirmasi("Hapus anggota " + anggota + "?")) {
            data.anggota.hapus(anggota);
            anggota();
        }
    }

    void kategori() {
        data.muat();
        TextField cari = new TextField();
        cari.setPromptText("Cari nama kategori");
        ListView<String> daftar = new ListView<>();
        isiKategori(daftar, "");
        cari.textProperty().addListener((nilai, lama, baru) -> isiKategori(daftar, baru));
        HBox tombol = new HBox(8, aplikasi.tombol("Tambah kategori", () -> simpanKategori(null)),
                aplikasi.tombol("Ubah", () -> simpanKategori(aplikasi.pilihan(daftar))),
                aplikasi.tombol("Hapus", () -> hapusKategori(aplikasi.pilihan(daftar))));
        VBox isi = new VBox(12, cari, daftar, tombol);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Kategori", isi);
    }

    private void isiKategori(ListView<String> daftar, String pencarian) {
        String kata = pencarian.strip().toLowerCase(Locale.ROOT);
        daftar.getItems().setAll(data.kategori.semua().stream()
                .filter(nama -> nama.toLowerCase(Locale.ROOT).contains(kata))
                .toList());
    }

    private void simpanKategori(String lama) {
        TextField nama = new TextField(lama == null ? "" : lama);
        if (!aplikasi.formulir("Kategori", null, new String[]{"Nama kategori"}, nama)) return;
        String baru = aplikasi.wajib(nama);
        for (String kategori : data.kategori.semua()) {
            if (!kategori.equals(lama) && kategori.equalsIgnoreCase(baru)) {
                throw new IllegalArgumentException("Kategori sudah ada.");
            }
        }
        if (lama == null) {
            data.kategori.tambah(baru);
        } else {
            data.kategori.ganti(lama, baru);
        }
        kategori();
    }

    private void hapusKategori(String pilihan) {
        for (Buku buku : data.buku.semua()) {
            if (buku.kategori().equals(pilihan)) throw new IllegalArgumentException("Kategori masih dipakai buku.");
        }
        if (aplikasi.konfirmasi("Hapus kategori " + pilihan + "?")) {
            data.kategori.hapus(pilihan);
            kategori();
        }
    }

    // Menu Kelas: polanya sama dengan menu Kategori (cari, tambah, ubah, hapus). Hanya Admin yang melihat menunya.
    void kelas() {
        data.muat();
        TextField cari = new TextField();
        cari.setPromptText("Cari nama kelas");
        ListView<Kelas> daftar = new ListView<>();
        isiKelas(daftar, "");
        cari.textProperty().addListener((nilai, lama, baru) -> isiKelas(daftar, baru));
        HBox tombol = new HBox(8, aplikasi.tombol("Tambah kelas", () -> simpanKelas(null)),
                aplikasi.tombol("Ubah", () -> simpanKelas(aplikasi.pilihan(daftar))),
                aplikasi.tombol("Hapus", () -> hapusKelas(aplikasi.pilihan(daftar))));
        VBox isi = new VBox(12, cari, daftar, tombol);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Kelas", isi);
    }

    private void isiKelas(ListView<Kelas> daftar, String pencarian) {
        String kata = pencarian.strip().toLowerCase(Locale.ROOT);
        daftar.getItems().setAll(data.kelas.semua().stream()
                .filter(kelas -> kelas.nama().toLowerCase(Locale.ROOT).contains(kata))
                .toList());
    }

    private void simpanKelas(Kelas lama) {
        TextField nama = new TextField(lama == null ? "" : lama.nama());
        if (!aplikasi.formulir("Kelas", "Contoh: X IPA 1 atau XI IPS 2", new String[]{"Nama kelas"}, nama)) return;
        Kelas baru = new Kelas(nama.getText());
        for (Kelas kelas : data.kelas.semua()) {
            if (!kelas.equals(lama) && kelas.nama().equalsIgnoreCase(baru.nama())) {
                throw new IllegalArgumentException("Kelas sudah ada.");
            }
        }
        if (lama == null) data.kelas.tambah(baru);
        else data.kelas.ganti(lama, baru);
        kelas();
    }

    private void hapusKelas(Kelas kelas) {
        // Jika kelas masih dipakai anggota, KelasDaoMySql.hapus() melempar pesan yang jelas.
        if (aplikasi.konfirmasi("Hapus kelas " + kelas + "?")) {
            data.kelas.hapus(kelas);
            kelas();
        }
    }

    // Menu Penerbit: polanya sama dengan menu Kategori. Hanya Admin yang melihat menunya.
    void penerbit() {
        data.muat();
        TextField cari = new TextField();
        cari.setPromptText("Cari nama atau kota penerbit");
        ListView<Penerbit> daftar = new ListView<>();
        isiPenerbit(daftar, "");
        cari.textProperty().addListener((nilai, lama, baru) -> isiPenerbit(daftar, baru));
        HBox tombol = new HBox(8, aplikasi.tombol("Tambah penerbit", () -> simpanPenerbit(null)),
                aplikasi.tombol("Ubah", () -> simpanPenerbit(aplikasi.pilihan(daftar))),
                aplikasi.tombol("Hapus", () -> hapusPenerbit(aplikasi.pilihan(daftar))));
        VBox isi = new VBox(12, cari, daftar, tombol);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Penerbit", isi);
    }

    private void isiPenerbit(ListView<Penerbit> daftar, String pencarian) {
        String kata = pencarian.strip().toLowerCase(Locale.ROOT);
        daftar.getItems().setAll(data.penerbit.semua().stream()
                .filter(penerbit -> penerbit.toString().toLowerCase(Locale.ROOT).contains(kata))
                .toList());
    }

    private void simpanPenerbit(Penerbit lama) {
        TextField nama = new TextField(lama == null ? "" : lama.nama());
        TextField kota = new TextField(lama == null ? "" : lama.kota());
        if (!aplikasi.formulir("Penerbit", null, new String[]{"Nama penerbit", "Kota"}, nama, kota)) return;
        Penerbit baru = new Penerbit(nama.getText(), kota.getText());
        for (Penerbit penerbit : data.penerbit.semua()) {
            if (!penerbit.equals(lama) && penerbit.nama().equalsIgnoreCase(baru.nama())) {
                throw new IllegalArgumentException("Penerbit sudah ada.");
            }
        }
        if (lama == null) data.penerbit.tambah(baru);
        else data.penerbit.ganti(lama, baru);
        penerbit();
    }

    private void hapusPenerbit(Penerbit penerbit) {
        // Jika penerbit masih dipakai buku, PenerbitDaoMySql.hapus() melempar pesan yang jelas.
        if (aplikasi.konfirmasi("Hapus penerbit " + penerbit + "?")) {
            data.penerbit.hapus(penerbit);
            penerbit();
        }
    }

    void akun() {
        ListView<Akun> daftar = new ListView<>();
        daftar.getItems().addAll(data.akun.semua());
        daftar.setCellFactory(tabel -> new ListCell<>() {
            @Override
            protected void updateItem(Akun akun, boolean kosong) {
                super.updateItem(akun, kosong);
                setText(kosong || akun == null ? null : akun.nama() + " · " + akun.peran());
            }
        });
        HBox tombol = new HBox(8, aplikasi.tombol("Tambah akun", this::tambahAkun),
                aplikasi.tombol("Ubah peran", () -> aturAkun(aplikasi.pilihan(daftar), true)),
                aplikasi.tombol("Hapus", () -> aturAkun(aplikasi.pilihan(daftar), false)));
        VBox isi = new VBox(12, daftar, tombol);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Kelola pengguna", isi);
    }

    private void tambahAkun() {
        TextField nama = new TextField();
        PasswordField sandi = new PasswordField();
        // Akun baru selalu Petugas: Admin hanya boleh satu akun.
        if (!aplikasi.formulir("Tambah akun (Petugas)", "Admin hanya boleh satu akun, jadi akun baru berperan Petugas.",
                new String[]{"Username", "Password"}, nama, sandi)) return;
        String username = aplikasi.wajib(nama);
        char[] password = sandi.getText().toCharArray();
        data.akun.tambah(new Petugas(username), password);
        akun();
    }

    private void aturAkun(Akun akun, boolean ubah) {
        if (aplikasi.akunSendiri(akun)) throw new IllegalArgumentException("Akun ini sedang digunakan.");
        if (ubah) {
            // Periksa dulu sebelum bertanya konfirmasi. Petugas tidak boleh jadi Admin, Admin satu-satunya tidak boleh turun.
            if (!akun.admin() || data.akun.semua().stream().filter(Akun::admin).count() <= 1) {
                throw new IllegalArgumentException(akun.admin()
                        ? AkunDaoMySql.PESAN_ADMIN + " Admin ini tidak bisa diturunkan." : AkunDaoMySql.PESAN_ADMIN);
            }
            Akun baru = akun.gantiPeran();
            if (aplikasi.konfirmasi("Ubah peran " + akun.nama() + " menjadi " + baru.peran() + "?")) {
                data.akun.atur(akun, true);
                akun();
            }
        } else if (aplikasi.konfirmasi("Hapus akun " + akun.nama() + "?")) {
            data.akun.atur(akun, false);
            akun();
        }
    }
}
