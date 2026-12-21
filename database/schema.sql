-- Skema database Perpustakaan Sekolah (SK-02)
-- Impor: mysql -u root < database/schema.sql
-- Perhatian: database lama dengan nama yang sama akan dihapus.

DROP DATABASE IF EXISTS perpustakaan_sekolah;
CREATE DATABASE perpustakaan_sekolah CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE perpustakaan_sekolah;

-- Akun yang bisa login ke aplikasi
CREATE TABLE pengguna (
    id_pengguna     INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    kata_sandi_hash VARCHAR(255) NOT NULL,
    nama            VARCHAR(100) NOT NULL,
    peran           ENUM('ADMIN', 'PETUGAS') NOT NULL,
    aktif           BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE = InnoDB;

-- Siswa dan guru. Siswa wajib punya kelas, guru tidak punya kelas.
CREATE TABLE anggota (
    id_anggota     INT AUTO_INCREMENT PRIMARY KEY,
    no_induk       VARCHAR(20)  NOT NULL UNIQUE,
    nama           VARCHAR(100) NOT NULL,
    jenis          ENUM('SISWA', 'GURU') NOT NULL,
    kelas          VARCHAR(20)  NULL,
    email          VARCHAR(100) NULL,
    status         ENUM('AKTIF', 'DITANGGUHKAN', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    CONSTRAINT cek_anggota_jenis CHECK (
        (jenis = 'SISWA' AND kelas IS NOT NULL)
        OR (jenis = 'GURU' AND kelas IS NULL)
    )
) ENGINE = InnoDB;

-- Data judul buku. ISBN boleh kosong untuk buku lama atau terbitan sekolah.
CREATE TABLE buku (
    id_buku      INT AUTO_INCREMENT PRIMARY KEY,
    isbn         VARCHAR(20)  NULL UNIQUE,
    judul        VARCHAR(200) NOT NULL,
    penulis      VARCHAR(100) NOT NULL,
    penerbit     VARCHAR(100) NOT NULL,
    tahun_terbit SMALLINT     NOT NULL,
    kategori     VARCHAR(30)  NOT NULL,
    harga        INT          NOT NULL,
    CONSTRAINT cek_buku_harga CHECK (harga > 0)
) ENGINE = InnoDB;

-- Salinan fisik setiap buku
CREATE TABLE eksemplar (
    id_eksemplar   INT AUTO_INCREMENT PRIMARY KEY,
    id_buku        INT         NOT NULL,
    kode_eksemplar VARCHAR(30) NOT NULL UNIQUE,
    lokasi_rak     VARCHAR(30) NOT NULL,
    status         ENUM('TERSEDIA', 'DIPINJAM', 'HILANG', 'RUSAK') NOT NULL DEFAULT 'TERSEDIA',
    CONSTRAINT fk_eksemplar_buku FOREIGN KEY (id_buku) REFERENCES buku (id_buku) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Data utama transaksi peminjaman
CREATE TABLE peminjaman (
    id_peminjaman       INT AUTO_INCREMENT PRIMARY KEY,
    id_anggota          INT  NOT NULL,
    id_pengguna         INT  NOT NULL,
    tanggal_pinjam      DATE NOT NULL,
    tanggal_jatuh_tempo DATE NOT NULL,
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota) REFERENCES anggota (id_anggota) ON DELETE RESTRICT,
    CONSTRAINT fk_peminjaman_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna (id_pengguna) ON DELETE RESTRICT,
    CONSTRAINT cek_peminjaman_tanggal CHECK (tanggal_jatuh_tempo >= tanggal_pinjam)
) ENGINE = InnoDB;

-- Buku yang dipinjam dalam satu transaksi
CREATE TABLE detail_peminjaman (
    id_detail     INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    id_eksemplar  INT NOT NULL,
    CONSTRAINT uq_detail UNIQUE (id_peminjaman, id_eksemplar),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (id_peminjaman) REFERENCES peminjaman (id_peminjaman) ON DELETE RESTRICT,
    CONSTRAINT fk_detail_eksemplar FOREIGN KEY (id_eksemplar) REFERENCES eksemplar (id_eksemplar) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Pengembalian satu buku. Buku hilang juga dicatat di sini.
CREATE TABLE pengembalian (
    id_pengembalian INT AUTO_INCREMENT PRIMARY KEY,
    id_detail       INT  NOT NULL UNIQUE,
    id_pengguna     INT  NOT NULL,
    tanggal_kembali DATE NOT NULL,
    kondisi         ENUM('BAIK', 'HILANG') NOT NULL DEFAULT 'BAIK',
    CONSTRAINT fk_pengembalian_detail FOREIGN KEY (id_detail) REFERENCES detail_peminjaman (id_detail) ON DELETE RESTRICT,
    CONSTRAINT fk_pengembalian_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna (id_pengguna) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Denda keterlambatan atau ganti rugi buku hilang. tanggal_lunas kosong berarti belum lunas.
CREATE TABLE denda (
    id_denda            INT AUTO_INCREMENT PRIMARY KEY,
    id_pengembalian     INT  NOT NULL,
    jenis               ENUM('TERLAMBAT', 'HILANG') NOT NULL,
    jumlah              INT  NOT NULL,
    tanggal_lunas       DATE NULL,
    id_pengguna_pelunas INT  NULL,
    CONSTRAINT uq_denda UNIQUE (id_pengembalian, jenis),
    CONSTRAINT fk_denda_pengembalian FOREIGN KEY (id_pengembalian) REFERENCES pengembalian (id_pengembalian) ON DELETE RESTRICT,
    CONSTRAINT fk_denda_pelunas FOREIGN KEY (id_pengguna_pelunas) REFERENCES pengguna (id_pengguna) ON DELETE RESTRICT,
    CONSTRAINT cek_denda_jumlah CHECK (jumlah > 0)
) ENGINE = InnoDB;
