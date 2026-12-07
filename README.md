# SIPERPUS Desktop

SIPERPUS memakai JavaFX dan MySQL lokal. Dari PowerShell, buka folder proyek yang berisi Siperpus.java. Gunakan JDK 24 atau lebih baru dan MySQL Server 8 pada Windows 64-bit.

## Yang perlu dipasang

| Program | Untuk apa | Wajib? |
|---|---|---|
| JDK 24 atau lebih baru (disarankan JDK 26) | Menjalankan aplikasi Java | Wajib |
| MySQL Server 8.0 / 8.4 | Menyimpan data perpustakaan | Wajib |
| MySQL Workbench | Melihat isi database lewat tampilan | Opsional |
| Git | Mengambil proyek dari GitHub | Opsional (bisa unduh ZIP) |
| Koneksi internet | JavaFX dan driver MySQL diunduh otomatis saat pertama dibuka | Wajib saat pertama kali |

Semua perintah di bawah dijalankan di **PowerShell**.

## Langkah instalasi

### 1. Pasang JDK dan Git

```powershell
winget install --id EclipseAdoptium.Temurin.26.JDK -e
```

```powershell
winget install --id Git.Git -e
```

Tutup PowerShell, buka lagi, lalu cek versinya. Java harus versi 24 ke atas.

```powershell
java -version
```

```powershell
git --version
```

Tanpa winget, unduh JDK dari https://adoptium.net dan Git dari https://git-scm.com/download/win.

### 2. Pasang MySQL Server

1. Unduh **MySQL Installer** dari https://dev.mysql.com/downloads/installer/ (pilih yang ukurannya besar, "mysql-installer-community").
2. Pilih **MySQL Server** dan **MySQL Workbench**.
3. Saat diminta, buat **password root** dan catat baik-baik. Password ini dipakai di langkah 4 dan 5.
4. Biarkan pengaturan lain bawaan: port **3306**, berjalan sebagai **Windows Service**.

Cek MySQL sudah berjalan (Status harus `Running`):

```powershell
Get-Service MySQL*
```

### 3. Ambil proyek

```powershell
git clone https://github.com/yokkss/siperpus-desktop.git
```

```powershell
cd siperpus-desktop
```

Tanpa Git: buka https://github.com/yokkss/siperpus-desktop, klik **Code → Download ZIP**, ekstrak, lalu buka folder hasil ekstrak di PowerShell.

### 4. Siapkan MySQL untuk aplikasi (sekali saja)

```powershell
java Siperpus.java --siapkan-mysql
```

Ketik password root MySQL saat diminta. Jika ini pengaturan pertama, buat password login untuk admin SIPERPUS. Dua password itu punya fungsi berbeda.

Program membuat delapan tabel (kategori, kelas, penerbit, buku, anggota, akun, peminjaman, detail_peminjaman) dari `sql/siperpus.sql`, mengisi data contoh dari `sql/data-contoh.sql` (12 kategori, 12 kelas, 10 penerbit, 17 buku, 12 anggota) hanya saat database baru dibuat, menyiapkan izin akun aplikasi untuk delapan tabel, dan mempertahankan katalog yang sudah ada. Pengaturan dapat dijalankan kembali. Konfigurasi lama harus menunjuk ke akun siperpus_app pada server lokal yang sama. Simpan database.local.properties hanya di komputer sendiri.

**Database lama (sebelum ada Kelas dan Penerbit):** cukup jalankan perintah di atas sekali lagi. Program menambahkan tabel kelas dan penerbit, menambah kolom `anggota.kelas_id` dan `buku.penerbit_id`, lalu mengisi data lama dengan nilai default: semua anggota lama masuk kelas "Belum ada kelas" dan semua buku lama memakai penerbit "Tidak diketahui". Setelah itu Admin bisa mengganti kelas dan penerbitnya lewat menu Data anggota dan Data buku. Data contoh baru tidak dimasukkan otomatis ke database lama.

### 5. Buka aplikasi

```powershell
java Siperpus.java
```

Saat pertama dibuka, launcher mengunduh JavaFX dan driver MySQL jika belum tersedia. Katalog terbuka untuk pengunjung. Untuk mulai mencatat transaksi:

1. Login dengan username admin dan password yang dibuat saat persiapan.
2. Di Kelola pengguna, buat akun Petugas (boleh banyak). Admin hanya satu akun, jadi akun baru selalu Petugas, Petugas tidak bisa dijadikan Admin, dan Admin tidak bisa diturunkan atau dihapus. Di Data anggota (atau tombol Tambah anggota di Dashboard), tambahkan anggota perpustakaan. Admin dan Petugas sama-sama boleh menambah anggota, tetapi mengubah dan menghapus anggota hanya untuk Admin. Buku bisa ditambah, diubah, dan dihapus oleh Admin maupun Petugas. Setiap anggota harus punya Kelas dan setiap buku harus punya Penerbit. Kategori, Kelas, dan Penerbit dikelola di menu masing-masing dan hanya untuk Admin. Kelas yang masih dipakai anggota atau penerbit yang masih dipakai buku tidak bisa dihapus.
3. Login sebagai Admin atau Petugas (keduanya boleh mencatat transaksi), buka Peminjaman, pilih anggota dan satu sampai tiga buku.
4. Di Pengembalian, pilih satu eksemplar. Masa pinjam tiga hari dan dendanya Rp10.000 per buku per hari setelah jatuh tempo.
5. Buka Laporan, isi tanggal Dari dan Sampai, pilih jenis laporan, lalu tekan Tampilkan. Tersedia tiga jenis: Laporan peminjaman, Laporan keterlambatan (beserta denda), dan Buku terpopuler. Riwayat dan denda yang telah dicatat tetap tersedia setelah aplikasi dibuka kembali.

Peminjaman ditolak dengan pesan kesalahan jika stok buku habis, anggota akan memegang lebih dari 3 buku, atau tanggal tidak valid. Transaksi yang ditolak tidak mengubah stok maupun riwayat.

## Struktur tabel

| Tabel | Kolom |
|---|---|
| kategori | id (PK, auto), nama (unik) |
| kelas | id (PK, auto), nama VARCHAR(30) (unik) |
| penerbit | id (PK, auto), nama VARCHAR(150) (unik), kota VARCHAR(80) |
| buku | isbn (PK), judul, penulis, kategori_id (FK kategori), penerbit_id (FK penerbit), stok |
| anggota | nomor (PK), nama, kontak, kelas_id (FK kelas) |
| akun | username (PK), sandi, peran (Admin atau Petugas) |
| peminjaman | id (PK, auto), nomor_anggota (FK anggota), tanggal_pinjam, jatuh_tempo |
| detail_peminjaman | peminjaman_id + urutan (PK), isbn (FK buku), tanggal_kembali, denda |

## Mengelola akun langsung di MySQL

Password akun disimpan apa adanya di kolom `sandi` (hanya untuk demo), jadi akun bisa dibuat dan diubah langsung di MySQL Workbench:

```sql
USE siperpus;
INSERT INTO akun (username, sandi, peran) VALUES ('petugas1', 'petugas123', 'Petugas');
UPDATE akun SET sandi = 'admin12345' WHERE username = 'admin';
SELECT username, sandi, peran FROM akun;
```

Kolom `peran` hanya boleh berisi `Admin` atau `Petugas`.

## Membaca kode

Mulai dari src/view/SiperpusDesktop.java untuk tampilan. MenuData.java menangani buku, kategori, kelas, penerbit, anggota, dan akun. MenuTransaksi.java menangani pinjam, kembali, dan laporan. DataPerpustakaan.java memuat data terbaru saat menu dibuka. Kolom buku.stok menyimpan total eksemplar. Jumlah tersedia dihitung dari total dikurangi detail pinjaman yang tanggal kembalinya masih kosong.

Isi paket di src, dari lapisan paling atas ke paling bawah:

- view: tampilan JavaFX (SiperpusDesktop, MenuData, MenuTransaksi) dan siperpus.css.
- app: DataPerpustakaan, perangkai semua DAO dan service.
- service: PeminjamanService (aturan peminjaman) dan Laporan, kelas abstrak dengan tiga subclass: LaporanPeminjaman, LaporanKeterlambatan, LaporanBukuTerpopuler.
- dao: interface generik Dao<T, ID>, DaoMemori sebagai dasar, dan DAO MySQL yang memakai PreparedStatement.
- db: Koneksi dan Sql (pembantu PreparedStatement). Transaksi master-detail dengan commit dan rollback ada di PeminjamanDaoMySql.simpan().
- model: Buku, Anggota, Kelas, Penerbit, Peminjaman, DetailPeminjaman, Akun (induk Admin dan Petugas), serta PerhitunganDenda dan implementasinya DendaHarian.
- exception: DataAksesException, StokTidakCukupException, BatasPinjamException, dan TanggalTidakValidException.
- util: Rupiah dan Validasi.
- setup: SiapkanMySql, program persiapan database yang dijalankan lewat `java Siperpus.java --siapkan-mysql`.

Paket di atas hanya boleh memakai paket di bawahnya. util dan exception tidak bergantung ke paket lain.
