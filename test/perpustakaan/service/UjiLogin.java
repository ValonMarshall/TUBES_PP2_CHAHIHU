package perpustakaan.service;

import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.PenggunaDaoMysql;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;

/** Uji login (U01 sampai U03) dan kelola akun. */
public class UjiLogin {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        PenggunaDaoMysql dao = new PenggunaDaoMysql();
        LoginService login = new LoginService(dao);
        PenggunaService akun = new PenggunaService(dao);

        Uji.sama("U01 admin masuk sebagai ADMIN", Peran.ADMIN, login.masuk("admin", "Admin123!".toCharArray()).getPeran());
        Uji.sama("petugas masuk sebagai PETUGAS", Peran.PETUGAS,
                login.masuk("petugas1", "Petugas123!".toCharArray()).getPeran());
        Uji.sama("spasi di username diabaikan", "admin", login.masuk("  admin ", "Admin123!".toCharArray()).getUsername());
        ditolak("U02 kata sandi salah", "Username atau kata sandi salah.", () -> login.masuk("admin", "salah123".toCharArray()));
        ditolak("username tidak ada", "Username atau kata sandi salah.", () -> login.masuk("tidakada", "Admin123!".toCharArray()));
        ditolak("U03 isian kosong", "Username dan kata sandi wajib diisi.", () -> login.masuk(" ", new char[0]));
        ditolak("akun nonaktif", "Akun ini sudah dinonaktifkan.", () -> login.masuk("petugas2", "Petugas123!".toCharArray()));
        ditolak("SQL injection tidak lolos", "Username atau kata sandi salah.",
                () -> login.masuk("admin' OR '1'='1", "x".toCharArray()));

        Pengguna admin = login.masuk("admin", "Admin123!".toCharArray());
        Pengguna petugas = login.masuk("petugas1", "Petugas123!".toCharArray());
        int id = akun.tambah(admin, "petugas3", "Petugas Sore", Peran.PETUGAS, "Sore12345".toCharArray(),
                "Sore12345".toCharArray());
        Uji.cek("akun baru punya id", id > 0);
        Uji.sama("akun baru bisa login", "Petugas Sore", login.masuk("petugas3", "Sore12345".toCharArray()).getNama());
        Uji.cek("kata sandi disimpan sebagai hash",
                String.valueOf(DbUji.nilai("SELECT kata_sandi_hash FROM pengguna WHERE id_pengguna=?", id)).startsWith("pbkdf2$"));
        ditolak("username dipakai", "Username sudah dipakai.", () -> akun.tambah(admin, "petugas3", "X",
                Peran.PETUGAS, "Sore12345".toCharArray(), "Sore12345".toCharArray()));
        ditolak("username tidak sah", "Username 4 sampai 50 karakter, hanya huruf kecil, angka, titik, atau garis bawah.",
                () -> akun.tambah(admin, "Ab", "X", Peran.PETUGAS, "Sore12345".toCharArray(), "Sore12345".toCharArray()));
        ditolak("kata sandi lemah", "Kata sandi minimal 8 karakter dan berisi huruf serta angka.",
                () -> akun.tambah(admin, "petugas4", "X", Peran.PETUGAS, "pendek".toCharArray(), "pendek".toCharArray()));
        ditolak("konfirmasi berbeda", "Konfirmasi kata sandi tidak sama.",
                () -> akun.tambah(admin, "petugas4", "X", Peran.PETUGAS, "Sore12345".toCharArray(), "Sore12346".toCharArray()));
        ditolak("nama kosong", "Nama wajib diisi.",
                () -> akun.tambah(admin, "petugas4", " ", Peran.PETUGAS, "Sore12345".toCharArray(), "Sore12345".toCharArray()));
        ditolak("petugas tidak bisa menambah akun", "Hanya admin yang boleh mengelola akun.",
                () -> akun.tambah(petugas, "petugas4", "X", Peran.PETUGAS, "Sore12345".toCharArray(), "Sore12345".toCharArray()));

        akun.ubahAktif(admin, id, false);
        ditolak("akun yang dinonaktifkan tidak bisa login", "Akun ini sudah dinonaktifkan.",
                () -> login.masuk("petugas3", "Sore12345".toCharArray()));
        ditolak("admin tidak bisa menonaktifkan diri sendiri", "Akun yang sedang dipakai tidak bisa dinonaktifkan.",
                () -> akun.ubahAktif(admin, admin.getIdPengguna(), false));
        ditolak("akun yang tidak ada", "Akun tidak ditemukan.", () -> akun.ubahAktif(admin, 999, true));
        Uji.sama("daftar akun", 4, akun.semua(admin).size());
        Uji.selesai();
    }

    public static void ditolak(String nama, String pesan, Uji.Aksi aksi) {
        try {
            aksi.jalankan();
            Uji.cek(nama + " (diterima, seharusnya ditolak)", false);
        } catch (ValidasiException e) {
            Uji.sama(nama, pesan, e.getMessage());
        } catch (Exception e) {
            Uji.cek(nama + " (exception lain: " + e + ")", false);
        }
    }
}
