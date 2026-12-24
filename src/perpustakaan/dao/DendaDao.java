package perpustakaan.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import perpustakaan.model.DendaTertunggak;

/** Akses data denda dan pelunasannya. */
public interface DendaDao {

    boolean adaBelumLunas(int idAnggota) throws SQLException;

    /** Denda tercatat yang belum lunas, dicari dengan LIKE pada nama dan no induk anggota. */
    List<DendaTertunggak> cariBelumLunas(String kataKunci) throws SQLException;

    /**
     * Denda berjalan: buku yang lewat jatuh tempo dan belum dikembalikan,
     * dihitung sampai {@code hariIni}. Dicari dengan LIKE pada nama dan no induk.
     */
    List<DendaTertunggak> cariBerjalan(String kataKunci, LocalDate hariIni) throws SQLException;

    /**
     * Mengisi tanggal lunas dan petugas penerima. Jika semua denda anggota itu
     * sudah lunas, status DITANGGUHKAN diubah menjadi AKTIF. Keduanya dalam satu transaksi.
     */
    void lunasi(int idDenda, int idPengguna, LocalDate tanggal) throws SQLException;
}