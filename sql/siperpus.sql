-- Skema SIPERPUS: 8 tabel (kategori, kelas, penerbit, buku, anggota, akun, peminjaman, detail_peminjaman). Aman dijalankan berulang kali karena memakai IF NOT EXISTS.
-- Jalankan dengan akun yang punya izin membuat database dan tabel.
CREATE DATABASE IF NOT EXISTS siperpus CHARACTER SET utf8mb4;
USE siperpus;

-- Master data 1: kategori buku.
CREATE TABLE IF NOT EXISTS kategori (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Master data 2: kelas anggota, misalnya X IPA 1 atau XI IPS 2.
CREATE TABLE IF NOT EXISTS kelas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- Master data 3: penerbit buku.
CREATE TABLE IF NOT EXISTS penerbit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(150) NOT NULL UNIQUE,
    kota VARCHAR(80) NOT NULL
) ENGINE=InnoDB;

-- Master data 4: buku. stok adalah total eksemplar, jumlah yang tersedia dihitung dari detail_peminjaman.
-- kategori dan penerbit dibuat lebih dulu karena buku menunjuk ke keduanya.
CREATE TABLE IF NOT EXISTS buku (
    isbn VARCHAR(20) PRIMARY KEY,
    judul VARCHAR(200) NOT NULL,
    penulis VARCHAR(150) NOT NULL,
    kategori_id INT NOT NULL,
    penerbit_id INT NOT NULL,
    stok INT NOT NULL CHECK (stok >= 0),
    FOREIGN KEY (kategori_id) REFERENCES kategori(id),
    FOREIGN KEY (penerbit_id) REFERENCES penerbit(id)
) ENGINE=InnoDB;

-- Master data 5: anggota perpustakaan. kelas dibuat lebih dulu karena anggota menunjuk ke kelas.
CREATE TABLE IF NOT EXISTS anggota (
    nomor VARCHAR(40) PRIMARY KEY,
    nama VARCHAR(150) NOT NULL,
    kontak VARCHAR(80) NOT NULL,
    kelas_id INT NOT NULL,
    FOREIGN KEY (kelas_id) REFERENCES kelas(id)
) ENGINE=InnoDB;

-- Akun staf. Peran hanya Admin atau Petugas. Password disimpan apa adanya (hanya untuk demo).
CREATE TABLE IF NOT EXISTS akun (
    username VARCHAR(80) PRIMARY KEY,
    sandi VARCHAR(100) NOT NULL,
    peran ENUM('Admin','Petugas') NOT NULL
) ENGINE=InnoDB;

-- Transaksi header: satu baris per transaksi peminjaman.
CREATE TABLE IF NOT EXISTS peminjaman (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nomor_anggota VARCHAR(40) NOT NULL,
    tanggal_pinjam DATE NOT NULL,
    jatuh_tempo DATE NOT NULL,
    FOREIGN KEY (nomor_anggota) REFERENCES anggota(nomor) ON UPDATE CASCADE,
    CHECK (jatuh_tempo >= tanggal_pinjam)
) ENGINE=InnoDB;

-- Transaksi detail: satu baris per eksemplar yang dipinjam, maksimal 3 baris per transaksi.
CREATE TABLE IF NOT EXISTS detail_peminjaman (
    peminjaman_id INT NOT NULL,
    urutan TINYINT NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    tanggal_kembali DATE,
    denda BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (peminjaman_id, urutan),
    FOREIGN KEY (peminjaman_id) REFERENCES peminjaman(id),
    FOREIGN KEY (isbn) REFERENCES buku(isbn) ON UPDATE CASCADE,
    CHECK (urutan BETWEEN 1 AND 3),
    CHECK (denda >= 0),
    INDEX (isbn, tanggal_kembali)
) ENGINE=InnoDB;
