Nama dan NIM anggota :
243040030 - Dion Marshall Avalon Adhiseputro
243040021 - Tanwirul Fuadhilan
243040024 - Reiza Mohamad Aliditia
243040033 - Nasywa Nur Afiffah Salma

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
Connector : MySQL Connector/J 9.5.0 (file `lib/mysql-connector-j-9.5.0.jar`, sudah ada di repositori)

Aplikasi dibangun tanpa build tool (tanpa Maven atau Gradle). Library yang dipakai hanya Java Swing bawaan JDK dan Connector/J.

cara impor SQL :

1. Jalankan Laragon, lalu klik Start All sampai MySQL berjalan.
2. Buka terminal di folder `tubes_pp2_chahihu`.
3. Buat database dan tabel:
   `cmd /c "mysql -u root < database\schema.sql"`
4. Isi data uji (boleh dilewati jika ingin mulai dari database kosong):
   `cmd /c "mysql -u root < database\data_uji.sql"`

Di CMD, perintahnya cukup `mysql -u root < database\schema.sql`. Tanda `<` tidak bisa dipakai langsung di PowerShell, karena itu perintah di atas memakai `cmd /c`.
Jika perintah `mysql` tidak dikenali, pakai path lengkap dari Laragon, misalnya
`D:\laragon\bin\mysql\mysql-8.4.3-winx64\bin\mysql.exe`, atau impor lewat HeidiSQL (File > Run SQL file).
Peringatan: `schema.sql` menghapus database `perpustakaan_sekolah` lalu membuatnya ulang.

konfigurasi contoh :
Salin `db.properties.example` menjadi `db.properties` di folder yang sama, lalu sesuaikan isinya:

```
db.url=jdbc:mysql://localhost:3306/perpustakaan_sekolah
db.user=root
db.password=
```

File `db.properties` berisi kredensial asli, jadi tidak ikut di-commit (sudah ada di `.gitignore`).

build/run :
Jalankan dari folder `tubes_pp2_chahihu` (PowerShell atau CMD):

```
javac -encoding UTF-8 -d bin -cp "lib/*" -sourcepath src src/perpustakaan/Main.java
java -cp "bin;lib/*" perpustakaan.Main
```

Di Linux atau macOS, ganti `;` dengan `:` pada perintah `java`.

Menjalankan semua uji (butuh MySQL berjalan; uji akan mengimpor ulang `schema.sql` dan `data_uji.sql`, jadi jangan dipakai pada database berisi data penting):

```
powershell -ExecutionPolicy Bypass -File uji.ps1
```

Hasil yang diharapkan: baris terakhir `SEMUA UJI LULUS`. Uji GUI membuka beberapa jendela sebentar; jangan memakai mouse selama uji berjalan.

cara menyiapkan atau memakai akun dummy untuk pengujian :
Akun berikut dibuat oleh `database/data_uji.sql`. Semua data di file itu adalah data sintetis.

| Username | Kata sandi  | Peran   | Keterangan                                 |
| -------- | ----------- | ------- | ------------------------------------------ |
| admin    | Admin123!   | ADMIN   | Semua menu                                 |
| petugas1 | Petugas123! | PETUGAS | Tanpa menu Buku (kelola) dan Pengguna      |
| petugas2 | Petugas123! | PETUGAS | Nonaktif, untuk menguji login yang ditolak |

Kata sandi disimpan sebagai hash PBKDF2, bukan teks asli. Untuk membuat hash kata sandi baru:
`java -cp bin perpustakaan.util.HashSandi KataSandiBaru1`
Akun baru juga bisa dibuat dari menu Pengguna saat masuk sebagai admin.

Contoh data uji yang bisa langsung dicoba:

- Siswa aktif tanpa pinjaman: no induk `2023100004` (Salsa Putri).
- Siswa yang masih memegang buku terlambat: `2024100002` (ditolak saat meminjam).
- Siswa dengan denda belum lunas: `2023100003` (status DITANGGUHKAN).
- Guru: `198501012010011001` (Budi Santoso).
- Eksemplar tersedia: `B001-01`, `B002-02`, `B004-02`, `B005-01`. Eksemplar rusak: `B006-02`.

Aturan bisnis :
| | Siswa | Guru |
|---|---|---|
| Batas pinjam | 3 buku | 5 buku |
| Lama pinjam | 7 hari | 14 hari |
| Denda terlambat | Rp500 per buku per hari | Rp1.000 per buku per hari |

- Tanggal pinjam dan tanggal kembali diisi otomatis dengan tanggal hari ini.
- Kembali tepat pada tanggal jatuh tempo tidak didenda.
- Peminjaman ditolak jika anggota nonaktif, masih punya denda, masih memegang buku yang lewat jatuh tempo, atau kuota terlampaui.
- Buku hilang dicatat dari menu Pengembalian. Dendanya sebesar harga buku, ditambah denda terlambat jika sudah lewat jatuh tempo.
- Setiap denda membuat anggota DITANGGUHKAN. Anggota kembali AKTIF setelah semua dendanya lunas.

Struktur folder :

- `src/perpustakaan/model` : kelas data dan aturan (Anggota, Siswa, Guru, Eksemplar, dan lain-lain)
- `src/perpustakaan/dao` : interface DAO dan implementasi MySQL (PreparedStatement, transaksi)
- `src/perpustakaan/service` : validasi dan aturan proses bisnis
- `src/perpustakaan/view` : form Swing
- `src/perpustakaan/report` : laporan, pratinjau, dan cetak
- `src/perpustakaan/util` : koneksi, pesan error database, hash kata sandi, format tampilan
- `test/perpustakaan` : uji otomatis
- `database` : `schema.sql` dan `data_uji.sql`
