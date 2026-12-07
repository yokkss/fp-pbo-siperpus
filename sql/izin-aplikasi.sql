GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.buku TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.kategori TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.kelas TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.penerbit TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.anggota TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE, DELETE ON siperpus.akun TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT ON siperpus.peminjaman TO 'siperpus_app'@'127.0.0.1';
GRANT SELECT, INSERT, UPDATE (tanggal_kembali, denda) ON siperpus.detail_peminjaman TO 'siperpus_app'@'127.0.0.1';
