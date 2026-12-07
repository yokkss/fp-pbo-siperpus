package dao;

import db.Koneksi;
import db.Sql;
import exception.BatasPinjamException;
import exception.DataAksesException;
import exception.StokTidakCukupException;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import model.*;
import static util.Validasi.pastikan;

// Riwayat peminjaman hanya bertambah lewat simpan() dan berubah lewat kembalikan(), jadi tambah/ganti/hapus ditolak.
public class PeminjamanDaoMySql extends DaoMemori<Peminjaman, Integer> implements Dao<Peminjaman, Integer> {
    private final Koneksi koneksi;

    public PeminjamanDaoMySql(Koneksi koneksi) {
        super(pinjam -> pinjam.id);
        this.koneksi = koneksi;
    }

    public void muat(Connection db, List<Anggota> anggota, List<Buku> buku) throws SQLException {
        // Map mempercepat pencarian anggota dan buku berdasarkan nomor dan ISBN.
        Map<String, Anggota> perNomor = new HashMap<>();
        for (Anggota a : anggota) perNomor.put(a.nomor(), a);
        Map<String, Buku> perIsbn = new HashMap<>();
        for (Buku b : buku) perIsbn.put(b.isbn(), b);
        kosongkan();
        try (Statement p = db.createStatement(); ResultSet r = p.executeQuery(
                "SELECT id, nomor_anggota, tanggal_pinjam, jatuh_tempo FROM peminjaman ORDER BY id")) {
            while (r.next()) {
                super.tambah(new Peminjaman(r.getInt(1), perNomor.get(r.getString(2)),
                        r.getObject(3, LocalDate.class), r.getObject(4, LocalDate.class)));
            }
        }
        try (Statement p = db.createStatement(); ResultSet r = p.executeQuery(
                "SELECT peminjaman_id, urutan, isbn, tanggal_kembali, denda FROM detail_peminjaman ORDER BY peminjaman_id, urutan")) {
            while (r.next()) {
                cari(r.getInt(1)).orElseThrow().tambahDetail(new DetailPeminjaman(r.getInt(2),
                        perIsbn.get(r.getString(3)), r.getObject(4, LocalDate.class), r.getLong(5)));
            }
        }
    }

    @Override
    public void tambah(Peminjaman data) {
        throw new DataAksesException("Gunakan simpan() untuk mencatat peminjaman baru.");
    }

    @Override
    public void ganti(Peminjaman lama, Peminjaman baru) {
        throw new DataAksesException("Riwayat peminjaman tidak boleh diubah. Catat pengembalian dengan kembalikan().");
    }

    @Override
    public void hapus(Peminjaman data) {
        throw new DataAksesException("Riwayat peminjaman tidak boleh dihapus.");
    }

    // Pemeriksaan tanggal dan jumlah pilihan dilakukan PeminjamanService sebelum method ini dipanggil.
    //
    // Transaksi master-detail: satu baris header (peminjaman) dan beberapa baris detail (detail_peminjaman)
    // harus tersimpan bersama atau tidak sama sekali.
    //   setAutoCommit(false) -> mulai transaksi, tidak ada yang tersimpan sebelum commit()
    //   commit()             -> semua langkah berhasil, simpan permanen
    //   rollback()           -> ada yang gagal (termasuk exception aturan bisnis), batalkan semuanya
    public Peminjaman simpan(Anggota anggota, LocalDate tanggal, List<Buku> pilihan) {
        try (Connection db = koneksi.buka()) {
            db.setAutoCommit(false);
            try {
                periksaAnggota(db, anggota);
                periksaKuota(db, anggota, pilihan.size());
                periksaStok(db, pilihan);
                Peminjaman baru = simpanHeader(db, anggota, tanggal);
                simpanDetail(db, baru, pilihan);
                db.commit();
                return baru;
            } catch (SQLException | RuntimeException masalah) {
                db.rollback();
                throw masalah;
            }
        } catch (SQLException masalah) {
            throw Sql.pesan(masalah);
        }
    }

    private void periksaAnggota(Connection db, Anggota anggota) throws SQLException {
        int ada = Sql.angka(db, "SELECT COUNT(*) FROM anggota WHERE nomor = ?", anggota.nomor());
        pastikan(ada == 1, "Anggota sudah tidak terdaftar.");
    }

    // Buku yang belum dikembalikan ditambah pilihan baru tidak boleh melewati batas.
    private void periksaKuota(Connection db, Anggota anggota, int jumlahBaru) throws SQLException {
        int aktif = Sql.angka(db, """
                SELECT COUNT(*) FROM peminjaman p JOIN detail_peminjaman d ON p.id = d.peminjaman_id
                WHERE p.nomor_anggota = ? AND d.tanggal_kembali IS NULL
                """, anggota.nomor());
        if (aktif + jumlahBaru > Peminjaman.BATAS_BUKU) {
            throw BatasPinjamException.bukuAktif(anggota.nama(), aktif, Peminjaman.BATAS_BUKU);
        }
    }

    // Dua pilihan judul yang sama memerlukan dua eksemplar, jadi pilihan dikelompokkan per buku dulu.
    private void periksaStok(Connection db, List<Buku> pilihan) throws SQLException {
        Map<Buku, Long> jumlah = pilihan.stream().collect(Collectors.groupingBy(buku -> buku, Collectors.counting()));
        for (Map.Entry<Buku, Long> baris : jumlah.entrySet()) {
            String isbn = baris.getKey().isbn();
            int tersisa = Sql.angka(db, "SELECT stok FROM buku WHERE isbn = ?", isbn) - dipinjam(db, isbn);
            if (tersisa < baris.getValue()) {
                throw new StokTidakCukupException(baris.getKey().judul(), Math.max(0, tersisa));
            }
        }
    }

    static int dipinjam(Connection db, String isbn) throws SQLException {
        return Sql.angka(db, "SELECT COUNT(*) FROM detail_peminjaman WHERE isbn = ? AND tanggal_kembali IS NULL", isbn);
    }

    private Peminjaman simpanHeader(Connection db, Anggota anggota, LocalDate tanggal) throws SQLException {
        LocalDate tempo = tanggal.plusDays(Peminjaman.DURASI_HARI);
        try (PreparedStatement p = db.prepareStatement(
                "INSERT INTO peminjaman (nomor_anggota, tanggal_pinjam, jatuh_tempo) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, anggota.nomor());
            p.setObject(2, tanggal);
            p.setObject(3, tempo);
            p.executeUpdate();
            try (ResultSet kunci = p.getGeneratedKeys()) {
                if (!kunci.next()) throw new SQLException("Nomor transaksi tidak tersedia.");
                return new Peminjaman(kunci.getInt(1), anggota, tanggal, tempo);
            }
        }
    }

    private void simpanDetail(Connection db, Peminjaman peminjaman, List<Buku> pilihan) throws SQLException {
        for (int i = 0; i < pilihan.size(); i++) {
            Buku buku = pilihan.get(i);
            Sql.ubah(db, "INSERT INTO detail_peminjaman (peminjaman_id, urutan, isbn) VALUES (?, ?, ?)",
                    peminjaman.id, i + 1, buku.isbn());
            peminjaman.tambahDetail(new DetailPeminjaman(i + 1, buku, null, 0));
        }
    }

    // Tanggal kembali sudah diperiksa PeminjamanService. Denda dihitung oleh PerhitunganDenda lewat DetailPeminjaman.
    public void kembalikan(Peminjaman peminjaman, DetailPeminjaman detail, LocalDate tanggal) {
        pastikan(peminjaman.detail.contains(detail), "Detail transaksi tidak cocok.");
        long denda = detail.denda(peminjaman, tanggal);
        // Syarat tanggal_kembali IS NULL mencegah eksemplar yang sama dikembalikan dua kali.
        try (Connection db = koneksi.buka()) {
            int hasil = Sql.ubah(db, """
                    UPDATE detail_peminjaman SET tanggal_kembali = ?, denda = ?
                    WHERE peminjaman_id = ? AND urutan = ? AND tanggal_kembali IS NULL
                    """, tanggal, denda, peminjaman.id, detail.urutan);
            if (hasil != 1) throw new DataAksesException("Buku sudah kembali atau datanya berubah. Buka lagi menu Pengembalian.");
        } catch (SQLException e) { throw Sql.pesan(e); }
    }
}
