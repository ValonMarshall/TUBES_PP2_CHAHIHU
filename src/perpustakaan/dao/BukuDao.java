package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import perpustakaan.model.Buku;

/** Akses data judul buku. */
public interface BukuDao {

    /** Menyimpan buku baru dan mengembalikan id barunya. */
    int simpan(Buku buku) throws SQLException;

    void ubah(Buku buku) throws SQLException;

    /** True jika ISBN sudah dipakai buku lain selain {@code kecualiId}. ISBN null selalu false. */
    boolean adaIsbn(String isbn, int kecualiId) throws SQLException;

    /** Mencari dengan LIKE pada judul, penulis, dan ISBN. Kata kunci kosong berarti semua buku. */
    List<Buku> cari(String kataKunci) throws SQLException;
}