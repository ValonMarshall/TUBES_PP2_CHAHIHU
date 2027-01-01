package perpustakaan.service;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.PenggunaDao;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;
import perpustakaan.util.HashSandi;

/** Kelola akun admin dan petugas. Hanya admin yang boleh memakainya. */
public class PenggunaService {

    private final PenggunaDao penggunaDao;

    public PenggunaService(PenggunaDao penggunaDao) {
        this.penggunaDao = penggunaDao;
    }

    public List<Pengguna> semua(Pengguna pelaku) throws ValidasiException, SQLException {
        cekAdmin(pelaku);
        return penggunaDao.semua();
    }

    /** Menambah akun baru dan mengembalikan id-nya. */
    public int tambah(Pengguna pelaku, String username, String nama, Peran peran, char[] sandi, char[] ulangSandi)
            throws ValidasiException, SQLException {
        cekAdmin(pelaku);
        String user = username == null ? "" : username.trim();
        if (!user.matches("[a-z0-9_.]{4,50}")) {
            throw new ValidasiException("Username 4 sampai 50 karakter, hanya huruf kecil, angka, titik, atau garis bawah.");
        }
        String namaBersih = Validasi.wajib(nama, "Nama", 100);
        if (peran == null) {
            throw new ValidasiException("Peran wajib dipilih.");
        }
        if (!sandiKuat(sandi)) {
            throw new ValidasiException("Kata sandi minimal 8 karakter dan berisi huruf serta angka.");
        }
        if (!Arrays.equals(sandi, ulangSandi)) {
            throw new ValidasiException("Konfirmasi kata sandi tidak sama.");
        }
        if (penggunaDao.cariUsername(user).isPresent()) {
            throw new ValidasiException("Username sudah dipakai.");
        }
        return penggunaDao.simpan(new Pengguna(0, user, HashSandi.buat(sandi), namaBersih, peran, true));
    }

    public void ubahAktif(Pengguna pelaku, int idPengguna, boolean aktif) throws ValidasiException, SQLException {
        cekAdmin(pelaku);
        if (!aktif && pelaku.getIdPengguna() == idPengguna) {
            throw new ValidasiException("Akun yang sedang dipakai tidak bisa dinonaktifkan.");
        }
        try {
            penggunaDao.ubahAktif(idPengguna, aktif);
        } catch (DataBerubahException e) {
            throw new ValidasiException(e.getMessage());
        }
    }

    private static boolean sandiKuat(char[] sandi) {
        if (sandi == null || sandi.length < 8) {
            return false;
        }
        String s = new String(sandi);
        return s.chars().anyMatch(Character::isLetter) && s.chars().anyMatch(Character::isDigit);
    }

    private static void cekAdmin(Pengguna pelaku) throws ValidasiException {
        if (pelaku == null || pelaku.getPeran() != Peran.ADMIN) {
            throw new ValidasiException("Hanya admin yang boleh mengelola akun.");
        }
    }
}
