-- Data contoh: 12 kategori, 12 kelas, 10 penerbit, 17 buku, dan 12 anggota.
-- Dimuat otomatis saat database pertama kali dibuat oleh java Siperpus.java --siapkan-mysql.
-- Aman dijalankan ulang secara manual, baris yang sudah ada tidak diubah.
USE siperpus;

INSERT INTO kategori (nama)
VALUES ('Teknologi'), ('Sastra'), ('Sains'), ('Sejarah'), ('Biografi'), ('Ekonomi'),
       ('Pendidikan'), ('Agama'), ('Seni'), ('Anak'), ('Kesehatan'), ('Filsafat')
ON DUPLICATE KEY UPDATE nama = kategori.nama;

INSERT INTO kelas (nama)
VALUES ('X IPA 1'), ('X IPA 2'), ('X IPS 1'), ('X IPS 2'),
       ('XI IPA 1'), ('XI IPA 2'), ('XI IPS 1'), ('XI IPS 2'),
       ('XII IPA 1'), ('XII IPA 2'), ('XII IPS 1'), ('XII IPS 2')
ON DUPLICATE KEY UPDATE nama = kelas.nama;

INSERT INTO penerbit (nama, kota)
VALUES ('Gramedia Pustaka Utama', 'Jakarta'),
       ('Bentang Pustaka', 'Yogyakarta'),
       ('Mizan', 'Bandung'),
       ('Erlangga', 'Jakarta'),
       ('Informatika Bandung', 'Bandung'),
       ('Andi Offset', 'Yogyakarta'),
       ('Kepustakaan Populer Gramedia', 'Jakarta'),
       ('Hasta Mitra', 'Jakarta'),
       ('Republika', 'Jakarta'),
       ('Tim Pustaka Nusantara', 'Surabaya')
ON DUPLICATE KEY UPDATE nama = penerbit.nama;

INSERT INTO buku (isbn, judul, penulis, kategori_id, penerbit_id, stok)
VALUES
    ('9786020000019', 'Dasar Pemrograman Java', 'R. Pratama', (SELECT id FROM kategori WHERE nama = 'Teknologi'), (SELECT id FROM penerbit WHERE nama = 'Informatika Bandung'), 5),
    ('9786020000033', 'Basis Data', 'Ayu Wulandari', (SELECT id FROM kategori WHERE nama = 'Teknologi'), (SELECT id FROM penerbit WHERE nama = 'Informatika Bandung'), 4),
    ('9786020000040', 'Kumpulan Cerita Nusantara', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Sastra'), (SELECT id FROM penerbit WHERE nama = 'Tim Pustaka Nusantara'), 2),
    ('9786020000057', 'Laskar Pelangi', 'Andrea Hirata', (SELECT id FROM kategori WHERE nama = 'Sastra'), (SELECT id FROM penerbit WHERE nama = 'Bentang Pustaka'), 3),
    ('9786020000064', 'Bumi Manusia', 'Pramoedya Ananta Toer', (SELECT id FROM kategori WHERE nama = 'Sastra'), (SELECT id FROM penerbit WHERE nama = 'Hasta Mitra'), 3),
    ('9786020000071', 'Negeri 5 Menara', 'A. Fuadi', (SELECT id FROM kategori WHERE nama = 'Sastra'), (SELECT id FROM penerbit WHERE nama = 'Gramedia Pustaka Utama'), 2),
    ('9786020000088', 'Filosofi Teras', 'Henry Manampiring', (SELECT id FROM kategori WHERE nama = 'Filsafat'), (SELECT id FROM penerbit WHERE nama = 'Kepustakaan Populer Gramedia'), 4),
    ('9786020000095', 'Sapiens', 'Yuval Noah Harari', (SELECT id FROM kategori WHERE nama = 'Sejarah'), (SELECT id FROM penerbit WHERE nama = 'Kepustakaan Populer Gramedia'), 3),
    ('9786020000101', 'Atomic Habits', 'James Clear', (SELECT id FROM kategori WHERE nama = 'Pendidikan'), (SELECT id FROM penerbit WHERE nama = 'Gramedia Pustaka Utama'), 5),
    ('9786020000118', 'Clean Code', 'Robert C. Martin', (SELECT id FROM kategori WHERE nama = 'Teknologi'), (SELECT id FROM penerbit WHERE nama = 'Andi Offset'), 2),
    ('9786020000125', 'Cosmos', 'Carl Sagan', (SELECT id FROM kategori WHERE nama = 'Sains'), (SELECT id FROM penerbit WHERE nama = 'Gramedia Pustaka Utama'), 2),
    ('9786020000132', 'Habibie dan Ainun', 'B. J. Habibie', (SELECT id FROM kategori WHERE nama = 'Biografi'), (SELECT id FROM penerbit WHERE nama = 'Mizan'), 3),
    ('9786020000149', 'Dasar-dasar Ekonomi', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Ekonomi'), (SELECT id FROM penerbit WHERE nama = 'Erlangga'), 3),
    ('9786020000156', 'Seni Rupa Nusantara', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Seni'), (SELECT id FROM penerbit WHERE nama = 'Tim Pustaka Nusantara'), 2),
    ('9786020000163', 'Dongeng Anak Nusantara', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Anak'), (SELECT id FROM penerbit WHERE nama = 'Mizan'), 6),
    ('9786020000170', 'Gizi Seimbang untuk Keluarga', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Kesehatan'), (SELECT id FROM penerbit WHERE nama = 'Erlangga'), 3),
    ('9786020000187', 'Pengantar Studi Agama', 'Tim Pustaka', (SELECT id FROM kategori WHERE nama = 'Agama'), (SELECT id FROM penerbit WHERE nama = 'Republika'), 2)
ON DUPLICATE KEY UPDATE isbn = buku.isbn;

INSERT INTO anggota (nomor, nama, kontak, kelas_id)
VALUES
    ('A001', 'Budi Santoso', '081234560001', (SELECT id FROM kelas WHERE nama = 'X IPA 1')),
    ('A002', 'Siti Rahayu', '081234560002', (SELECT id FROM kelas WHERE nama = 'X IPA 2')),
    ('A003', 'Andi Pratama', '081234560003', (SELECT id FROM kelas WHERE nama = 'X IPS 1')),
    ('A004', 'Dewi Lestari', '081234560004', (SELECT id FROM kelas WHERE nama = 'X IPS 2')),
    ('A005', 'Rizky Ramadhan', '081234560005', (SELECT id FROM kelas WHERE nama = 'XI IPA 1')),
    ('A006', 'Putri Anggraini', '081234560006', (SELECT id FROM kelas WHERE nama = 'XI IPA 2')),
    ('A007', 'Fajar Nugroho', '081234560007', (SELECT id FROM kelas WHERE nama = 'XI IPS 1')),
    ('A008', 'Maya Sari', '081234560008', (SELECT id FROM kelas WHERE nama = 'XI IPS 2')),
    ('A009', 'Agus Setiawan', '081234560009', (SELECT id FROM kelas WHERE nama = 'XII IPA 1')),
    ('A010', 'Nur Aini', '081234560010', (SELECT id FROM kelas WHERE nama = 'XII IPA 2')),
    ('A011', 'Hendra Wijaya', '081234560011', (SELECT id FROM kelas WHERE nama = 'XII IPS 1')),
    ('A012', 'Lina Marlina', '081234560012', (SELECT id FROM kelas WHERE nama = 'XII IPS 2'))
ON DUPLICATE KEY UPDATE nomor = anggota.nomor;
