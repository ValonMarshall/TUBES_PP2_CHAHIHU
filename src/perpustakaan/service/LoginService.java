package perpustakaan.service;

import java.sql.SQLException;
import java.util.Optional;
import perpustakaan.dao.PenggunaDao;
import perpustakaan.model.Pengguna;
import perpustakaan.util.HashSandi;

/** Memeriksa username dan kata sandi saat login (F1). */
public class LoginService {

    private final PenggunaDao penggunaDao;

    public LoginService(PenggunaDao penggunaDao) {
        this.penggunaDao = penggunaDao;
    }

    /** Mengembalikan pengguna yang berhasil login. */
    public Pengguna masuk(String username, char[] sandi) throws ValidasiException, SQLException {
        String nama = username == null ? "" : username.trim();
        if (nama.isEmpty() || sandi == null || sandi.length == 0) {
            throw new ValidasiException("Username dan kata sandi wajib diisi.");
        }
        Optional<Pengguna> akun = penggunaDao.cariUsername(nama);
        if (akun.isEmpty() || !HashSandi.cocok(sandi, akun.get().getKataSandiHash())) {
            throw new ValidasiException("Username atau kata sandi salah.");
        }
        if (!akun.get().isAktif()) {
            throw new ValidasiException("Akun ini sudah dinonaktifkan.");
        }
        return akun.get();
    }
}
