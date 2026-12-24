-- Data uji sintetis Perpustakaan Sekolah. Semua nama dan nomor karangan.
-- Impor setelah schema.sql: mysql -u root < database/data_uji.sql
-- Tanggal ditulis relatif terhadap hari ini supaya data terlambat tetap terlambat saat demo.
--
-- Akun uji:
--   admin    / Admin123!    (ADMIN)
--   petugas1 / Petugas123!  (PETUGAS)
--   petugas2 / Petugas123!  (PETUGAS, nonaktif, untuk uji login ditolak)


USE perpustakaan_sekolah;


INSERT INTO pengguna (id_pengguna, username, kata_sandi_hash, nama, peran, aktif) VALUES
(1, 'admin',    'pbkdf2$100000$wxAJu4zlxXJjmeQ2DreWYw==$T+b+EWwI+H3WYGr+zbFFL0EV30LLu/5/bKpVysju4a8=', 'Admin Perpustakaan', 'ADMIN',   TRUE),
(2, 'petugas1', 'pbkdf2$100000$8TXrGWl/jdwLCIQjUFhuyg==$hX1HAvFZKT6O1XmehGxt8tpkJIZngpq1gGV7IDyniDM=', 'Petugas Pagi',       'PETUGAS', TRUE),
(3, 'petugas2', 'pbkdf2$100000$8TXrGWl/jdwLCIQjUFhuyg==$hX1HAvFZKT6O1XmehGxt8tpkJIZngpq1gGV7IDyniDM=', 'Petugas Lama',       'PETUGAS', FALSE);


INSERT INTO anggota (id_anggota, no_induk, nama, jenis, kelas, email, status) VALUES
(1, '2024100001',         'Andi Pratama',     'SISWA', 'X IPA 1',  'andi.pratama@contoh.sch.id', 'AKTIF'),
(2, '2024100002',         'Nur''aini Lestari', 'SISWA', 'X IPA 1',  'nuraini@contoh.sch.id',      'AKTIF'),
(3, '2023100003',         'Rizky Maulana',    'SISWA', 'XI IPS 2', 'rizky.m@contoh.sch.id',      'DITANGGUHKAN'),
(4, '2023100004',         'Salsa Putri',      'SISWA', 'XI IPS 2', NULL,                         'AKTIF'),
(5, '198501012010011001', 'Budi Santoso',     'GURU',  NULL,       'budi.santoso@contoh.sch.id', 'AKTIF'),
(6, '199003152015022002', 'Siti Rahmawati',   'GURU',  NULL,       'siti.r@contoh.sch.id',       'AKTIF');


INSERT INTO buku (id_buku, isbn, judul, penulis, penerbit, tahun_terbit, kategori, harga) VALUES
(1, '978-602-000-001-1', 'Matematika untuk SMA Kelas X',  'Tim Penyusun',   'Penerbit Pelajar',     2022, 'Pelajaran', 85000),
(2, NULL,                'Modul Praktikum Kimia Kelas X', 'Tim Guru Kimia', 'Perpustakaan Sekolah', 2023, 'Pelajaran', 35000),
(3, '978-602-000-003-5', 'Senja di Kota Hujan',           'Raka Aditya',    'Pustaka Cerita',       2019, 'Fiksi',     65000),
(4, '978-602-000-004-2', 'Jejak Para Penjelajah',         'Dewi Kartika',   'Pustaka Cerita',       2021, 'Fiksi',     58000),
(5, '978-602-000-005-9', 'Mengenal Energi Terbarukan',    'Hendra Wijaya',  'Ilmu Populer',         2020, 'Nonfiksi',  72000),
(6, '978-602-000-006-6', 'Kamus Lengkap Bahasa Inggris',  'Tim Redaksi',    'Bahasa Prima',         2018, 'Referensi', 120000);


-- Dua eksemplar per buku. Eksemplar 5 dan 7 sedang dipinjam, eksemplar 12 rusak.
INSERT INTO eksemplar (id_eksemplar, id_buku, kode_eksemplar, lokasi_rak, status) VALUES
(1,  1, 'B001-01', 'R-A1', 'TERSEDIA'),
(2,  1, 'B001-02', 'R-A1', 'TERSEDIA'),
(3,  2, 'B002-01', 'R-A2', 'TERSEDIA'),
(4,  2, 'B002-02', 'R-A2', 'TERSEDIA'),
(5,  3, 'B003-01', 'R-B1', 'DIPINJAM'),
(6,  3, 'B003-02', 'R-B1', 'TERSEDIA'),
(7,  4, 'B004-01', 'R-B1', 'DIPINJAM'),
(8,  4, 'B004-02', 'R-B1', 'TERSEDIA'),
(9,  5, 'B005-01', 'R-C1', 'TERSEDIA'),
(10, 5, 'B005-02', 'R-C1', 'TERSEDIA'),
(11, 6, 'B006-01', 'R-D1', 'TERSEDIA'),
(12, 6, 'B006-02', 'R-D1', 'RUSAK');


-- A: siswa, belum kembali, belum jatuh tempo
-- B: siswa, belum kembali, sudah lewat jatuh tempo 3 hari
-- C: siswa, kembali terlambat 2 hari, denda Rp1.000 belum lunas
-- D: guru, kembali terlambat 1 hari, denda Rp1.000 sudah lunas
-- E: guru, kembali tepat waktu
-- F: siswa, 40 hari lalu, kembali tepat waktu (untuk laporan periode lain)
INSERT INTO peminjaman (id_peminjaman, id_anggota, id_pengguna, tanggal_pinjam, tanggal_jatuh_tempo) VALUES
(1, 1, 2, CURDATE() - INTERVAL 2 DAY,  CURDATE() + INTERVAL 5 DAY),
(2, 2, 2, CURDATE() - INTERVAL 10 DAY, CURDATE() - INTERVAL 3 DAY),
(3, 3, 2, CURDATE() - INTERVAL 20 DAY, CURDATE() - INTERVAL 13 DAY),
(4, 5, 1, CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 16 DAY),
(5, 6, 2, CURDATE() - INTERVAL 25 DAY, CURDATE() - INTERVAL 11 DAY),
(6, 4, 2, CURDATE() - INTERVAL 40 DAY, CURDATE() - INTERVAL 33 DAY);


INSERT INTO detail_peminjaman (id_detail, id_peminjaman, id_eksemplar) VALUES
(1, 1, 5),
(2, 2, 7),
(3, 3, 1),
(4, 4, 9),
(5, 5, 3),
(6, 6, 2);


INSERT INTO pengembalian (id_pengembalian, id_detail, id_pengguna, tanggal_kembali, kondisi) VALUES
(1, 3, 2, CURDATE() - INTERVAL 11 DAY, 'BAIK'),
(2, 4, 1, CURDATE() - INTERVAL 15 DAY, 'BAIK'),
(3, 5, 2, CURDATE() - INTERVAL 12 DAY, 'BAIK'),
(4, 6, 2, CURDATE() - INTERVAL 35 DAY, 'BAIK');


INSERT INTO denda (id_denda, id_pengembalian, jenis, jumlah, tanggal_lunas, id_pengguna_pelunas) VALUES
(1, 1, 'TERLAMBAT', 1000, NULL, NULL),
(2, 2, 'TERLAMBAT', 1000, CURDATE() - INTERVAL 15 DAY, 1);
