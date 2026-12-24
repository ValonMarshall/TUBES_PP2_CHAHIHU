package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Anggota;

/** Akses data anggota. Baris dengan jenis SISWA dibaca sebagai Siswa, GURU sebagai Guru. */
public interface AnggotaDao {

    /** Menyimpan anggota baru dan mengembalikan id barunya. */
    int simpan(Anggota anggota) throws SQLException;

    /** Mengubah data anggota, termasuk statusnya. */
    void ubah(Anggota anggota) throws SQLException;

    Optional<Anggota> cariId(int idAnggota) throws SQLException;

    Optional<Anggota> cariNoInduk(String noInduk) throws SQLException;

    /** True jika no induk sudah dipakai anggota lain selain {@code kecualiId} (isi 0 untuk anggota baru). */
    boolean adaNoInduk(String noInduk, int kecualiId) throws SQLException;

    /** Mencari dengan LIKE pada nama dan no induk. Kata kunci kosong berarti semua anggota. */
    List<Anggota> cari(String kataKunci) throws SQLException;

    /** Daftar kelas siswa yang ada, untuk parameter laporan keterlambatan. */
    List<String> daftarKelas() throws SQLException;
}
