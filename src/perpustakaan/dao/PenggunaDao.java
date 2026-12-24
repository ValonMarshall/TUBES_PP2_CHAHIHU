package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Pengguna;

/** Akses data akun pengguna aplikasi. */
public interface PenggunaDao {

    /** Mencari akun untuk login. Akun nonaktif tetap dikembalikan; service yang menolaknya. */
    Optional<Pengguna> cariUsername(String username) throws SQLException;

    /** Semua akun, diurutkan menurut username. */
    List<Pengguna> semua() throws SQLException;

    /** Menyimpan akun baru dan mengembalikan id barunya. */
    int simpan(Pengguna pengguna) throws SQLException;

    /** Mengaktifkan atau menonaktifkan akun. */
    void ubahAktif(int idPengguna, boolean aktif) throws SQLException;
}