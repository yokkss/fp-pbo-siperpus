package view;

import app.DataPerpustakaan;
import exception.BatasPinjamException;
import exception.StokTidakCukupException;
import exception.TanggalTidakValidException;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Anggota;
import model.Buku;
import model.DetailPeminjaman;
import model.Peminjaman;
import service.BarisLaporan;
import service.Laporan;
import service.LaporanBukuTerpopuler;
import service.LaporanKeterlambatan;
import service.LaporanPeminjaman;
import util.Rupiah;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

class MenuTransaksi {
    private final SiperpusDesktop aplikasi;
    private final DataPerpustakaan data;

    MenuTransaksi(SiperpusDesktop aplikasi) {
        this.aplikasi = aplikasi;
        data = aplikasi.data;
    }

    void dashboard() {
        data.muat();
        long eksemplar = 0;
        long dipinjam = 0;
        for (Buku buku : data.buku.semua()) {
            eksemplar += buku.stok();
            dipinjam += data.transaksi.jumlahDipinjam(buku);
        }
        HBox ringkasan = new HBox(12, ringkasan("Total eksemplar", eksemplar),
                ringkasan("Anggota", data.anggota.semua().size()), ringkasan("Sedang dipinjam", dipinjam));
        Label judul = new Label("Transaksi terbaru");
        judul.getStyleClass().add("judul-bagian");
        VBox daftar = daftarTransaksi(data.pinjaman.semua());
        VBox isi = new VBox(12, ringkasan, judul, daftar);
        isi.getChildren().add(1, aplikasi.tombol("Tambah anggota", aplikasi::tambahAnggota));
        VBox.setVgrow(daftar, Priority.ALWAYS);
        aplikasi.halaman("Dashboard", isi);
    }

    private VBox ringkasan(String nama, long jumlah) {
        Label angka = new Label(String.valueOf(jumlah));
        angka.getStyleClass().add("angka-ringkasan");
        VBox kotak = new VBox(4, new Label(nama), angka);
        kotak.getStyleClass().add("ringkasan");
        kotak.setMaxWidth(Double.MAX_VALUE);
        kotak.setPrefWidth(160);
        HBox.setHgrow(kotak, Priority.ALWAYS);
        return kotak;
    }

    void peminjaman() {
        data.muat();
        VBox daftar = daftarTransaksi(data.pinjaman.semua());
        // Menu ini hanya terbuka setelah login, jadi Admin dan Petugas sama-sama boleh mencatat peminjaman.
        daftar.getChildren().add(aplikasi.tombol("Buat peminjaman", this::pinjam));
        aplikasi.halaman("Peminjaman", daftar);
    }

    private VBox daftarTransaksi(List<Peminjaman> transaksi) {
        ListView<Peminjaman> daftar = new ListView<>();
        daftar.setPlaceholder(new Label("Belum ada transaksi."));
        for (int i = transaksi.size() - 1; i >= 0; i--) {
            daftar.getItems().add(transaksi.get(i));
        }
        daftar.setCellFactory(tabel -> new ListCell<>() {
            @Override
            protected void updateItem(Peminjaman pinjaman, boolean kosong) {
                super.updateItem(pinjaman, kosong);
                if (kosong || pinjaman == null) {
                    setText(null);
                    return;
                }
                setText("#" + pinjaman.id + "  ·  " + pinjaman.anggota.nama() + "  ·  "
                        + pinjaman.detail.size() + " buku  |  Jatuh tempo: " + pinjaman.jatuhTempo());
            }
        });
        VBox panel = new VBox(10, daftar, aplikasi.tombol("Detail transaksi", () -> detail(aplikasi.pilihan(daftar))));
        VBox.setVgrow(daftar, Priority.ALWAYS);
        return panel;
    }

    private void detail(Peminjaman pinjaman) {
        StringBuilder pesan = new StringBuilder();
        pesan.append("Tanggal pinjam: ").append(pinjaman.tanggalPinjam).append("\n");
        for (DetailPeminjaman detail : pinjaman.detail) {
            pesan.append("\n").append(detail.buku.judul()).append(" · ");
            if (detail.tanggalKembali() == null) {
                pesan.append("Dipinjam");
            } else {
                pesan.append("Kembali ").append(detail.tanggalKembali())
                        .append(" · ").append(rupiah(detail.denda(pinjaman, detail.tanggalKembali())));
            }
        }
        aplikasi.tampilkan("Transaksi #" + pinjaman.id, pesan.toString());
    }

    private void pinjam() {
        if (data.anggota.semua().isEmpty()) throw new IllegalArgumentException("Tambahkan anggota terlebih dahulu.");
        List<Buku> tersedia = new ArrayList<>();
        for (Buku buku : data.buku.semua()) {
            if (data.transaksi.tersedia(buku) > 0) tersedia.add(buku);
        }
        if (tersedia.isEmpty()) throw new IllegalArgumentException("Tidak ada buku tersedia.");

        ComboBox<Anggota> anggota = aplikasi.kotakPilihan(data.anggota.semua());
        ComboBox<Buku> pertama = aplikasi.kotakPilihan(tersedia);
        ComboBox<Buku> kedua = aplikasi.kotakPilihan(tersedia);
        ComboBox<Buku> ketiga = aplikasi.kotakPilihan(tersedia);
        LocalDate jatuhTempo = LocalDate.now().plusDays(Peminjaman.DURASI_HARI);
        String[] label = {"Anggota", "Buku pertama", "Buku kedua (opsional)", "Buku ketiga (opsional)"};
        if (!aplikasi.formulir("Buat peminjaman", "Jatuh tempo: " + jatuhTempo, label,
                anggota, pertama, kedua, ketiga)) return;

        // Kotak pilihan yang belum diisi bernilai null, jadi hanya yang terisi masuk daftar.
        List<Buku> pilihan = Stream.of(pertama, kedua, ketiga)
                .map(ComboBox::getValue).filter(Objects::nonNull).toList();
        Peminjaman pinjaman;
        // try-catch: tiga exception aturan bisnis ditangkap di sini dan ditampilkan sebagai pesan, bukan membuat aplikasi crash.
        try {
            pinjaman = data.transaksi.pinjam(anggota.getValue(), pilihan);
        } catch (StokTidakCukupException | BatasPinjamException | TanggalTidakValidException masalah) {
            // Transaksi sudah dibatalkan di service atau DAO, jadi stok dan riwayat tidak berubah.
            aplikasi.galat("Peminjaman ditolak", masalah.getMessage());
            peminjaman();
            return;
        }
        peminjaman();
        aplikasi.tampilkan("Peminjaman disimpan", "Transaksi #" + pinjaman.id + " · Jatuh tempo " + pinjaman.jatuhTempo());
    }

    void pengembalian() {
        data.muat();
        ListView<BukuAktif> daftar = new ListView<>();
        daftar.setPlaceholder(new Label("Tidak ada buku yang masih dipinjam."));
        for (Peminjaman pinjaman : data.pinjaman.semua()) {
            for (DetailPeminjaman detail : pinjaman.detail) {
                if (detail.tanggalKembali() == null) daftar.getItems().add(new BukuAktif(pinjaman, detail));
            }
        }
        VBox isi = new VBox(12, daftar);
        VBox.setVgrow(daftar, Priority.ALWAYS);
        // Admin dan Petugas sama-sama boleh mencatat pengembalian.
        isi.getChildren().add(aplikasi.tombol("Kembalikan buku", () -> kembalikan(aplikasi.pilihan(daftar))));
        aplikasi.halaman("Pengembalian", isi);
    }

    private void kembalikan(BukuAktif buku) {
        DatePicker isian = new DatePicker(LocalDate.now());
        isian.setEditable(false);
        if (!aplikasi.formulir("Pengembalian", buku.detail.buku.judul(), new String[]{"Tanggal kembali"}, isian)) return;
        LocalDate tanggal = isian.getValue();
        try {
            data.transaksi.periksaTanggalKembali(buku.pinjaman, tanggal);
            long denda = buku.detail.denda(buku.pinjaman, tanggal);
            if (aplikasi.konfirmasi("Kembalikan " + buku.detail.buku.judul() + " dengan denda " + rupiah(denda) + "?")) {
                data.transaksi.kembalikan(buku.pinjaman, buku.detail, tanggal);
                pengembalian();
            }
        } catch (TanggalTidakValidException masalah) {
            aplikasi.galat("Pengembalian ditolak", masalah.getMessage());
        }
    }

    void laporan() {
        DatePicker dari = new DatePicker(LocalDate.now().minusDays(30));
        DatePicker sampai = new DatePicker(LocalDate.now());
        dari.setEditable(false);
        sampai.setEditable(false);
        // Ketiga subclass Laporan dipakai lewat tipe induknya, jadi layar tidak perlu tahu jenisnya.
        ComboBox<Laporan> jenis = aplikasi.kotakPilihan(List.of(new LaporanPeminjaman(data.pinjaman),
                new LaporanKeterlambatan(data.pinjaman), new LaporanBukuTerpopuler(data.pinjaman)));
        jenis.setValue(jenis.getItems().get(0));
        TableView<BarisLaporan> tabel = new TableView<>();
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Tidak ada data pada periode ini."));
        Label total = new Label();
        total.getStyleClass().add("judul-bagian");

        Runnable tampilkan = () -> tampilkanLaporan(jenis.getValue(), dari.getValue(), sampai.getValue(), tabel, total);
        HBox filter = new HBox(8, new Label("Dari"), dari, new Label("Sampai"), sampai, jenis,
                aplikasi.tombol("Tampilkan", tampilkan));
        VBox isi = new VBox(12, filter, tabel, total);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        aplikasi.halaman("Laporan", isi);
        tampilkan.run();
    }

    private void tampilkanLaporan(Laporan laporan, LocalDate dari, LocalDate sampai,
                                  TableView<BarisLaporan> tabel, Label total) {
        if (laporan == null) throw new IllegalArgumentException("Pilih jenis laporan.");
        if (dari == null || sampai == null) throw new IllegalArgumentException("Pilih tanggal Dari dan Sampai.");
        if (dari.isAfter(sampai)) throw new IllegalArgumentException("Tanggal Dari tidak boleh setelah tanggal Sampai.");
        data.muat();
        List<BarisLaporan> hasil = laporan.buat(dari, sampai);

        tabel.getColumns().clear();
        List<String> judulKolom = laporan.kolom();
        for (int i = 0; i < judulKolom.size(); i++) {
            int nomor = i;
            TableColumn<BarisLaporan, String> kolom = new TableColumn<>(judulKolom.get(i));
            kolom.setCellValueFactory(sel -> new SimpleStringProperty(sel.getValue().sel().get(nomor)));
            kolom.setSortable(false);
            tabel.getColumns().add(kolom);
        }
        tabel.getItems().setAll(hasil);
        total.setText(laporan.ringkasan(hasil));
    }

    private class BukuAktif {
        final Peminjaman pinjaman;
        final DetailPeminjaman detail;

        BukuAktif(Peminjaman pinjaman, DetailPeminjaman detail) {
            this.pinjaman = pinjaman;
            this.detail = detail;
        }

        @Override
        public String toString() {
            return "#" + pinjaman.id + "  ·  " + pinjaman.anggota.nama() + "  ·  " + detail.buku.judul()
                    + "  |  Denda hari ini: " + rupiah(detail.denda(pinjaman, LocalDate.now()));
        }
    }

    private String rupiah(long jumlah) {
        return Rupiah.format(jumlah);
    }
}
