Nama dan NIM anggota :
243040030 - Dion Marshall Avalon Adhiseputro
243040021 - Tanwirul Fuadhilan
243040024 - Reiza Mohamad Aliditia
243040033 - Nasywa Salma Nur Afifah

Deskripsi kasus :
Nama SK : SK-02 Perpustakaan Sekolah
Perpustakaan SMA mencatat peminjaman di buku besar, sehingga sulit melacak buku yang terlambat dan menghitung denda. Aplikasi dapat digunakan oleh admin dan petugas perpustakaan
• Proses bisnis:
a. Pendaftaran anggota (siswa dan guru dengan batas pinjam berbeda).
b. Peminjaman: eksemplar berubah status menjadi dipinjam. Ditolak jika kuota habis atau anggota masih punya denda.
c. Pengembalian: eksemplar kembali tersedia, lalu keterlambatan dihitung.
d. Denda: denda tercatat dan dilunasi, lalu status anggota kembali aktif.
• Tabel usulan: pengguna, anggota, buku, eksemplar, peminjaman + detail_peminjaman, pengembalian, denda.
• Laporan berparameter: laporan peminjaman per periode, atau daftar keterlambatan per kelas.
• Ide OOP: abstract class Anggota diturunkan ke Siswa dan Guru, dengan getBatasPinjam() dan hitungDenda() yang berbeda.

versi JDK :
java version "27.0.1.1" 2026-11-17
Java(TM) SE Runtime Environment (build 27.0.1.1+4-22)
Java HotSpot(TM) 64-Bit Server VM (build 27.0.1.1+4-22, mixed mode, sharing)
javac 27.0.1.1

IDE : Visual Studio Code 1.150.0
Laragon : Laragon v8.1.0
MySQL : MySQL v8.4.3
Connector :

cara impor SQL :

konfigurasi contoh :

build/run :

cara menyiapkan atau memakai akun dummy untuk pengujian :
