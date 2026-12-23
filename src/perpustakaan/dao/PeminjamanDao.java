package perpustakaan.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import perpustakaan.model.BarisBukuDipinjam;
import perpustakaan.model.BarisPeminjaman;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.PinjamanAktif;

/** Akses data transaksi peminjaman. */
public interface PeminjamanDao {

    /**
     * Menyimpan peminjaman, detailnya, dan mengubah setiap eksemplar menjadi
     * DIPINJAM dalam satu transaksi. Eksemplar diubah dengan
     * {@code ... WHERE status = 'TERSEDIA'}; jika tidak ada baris yang berubah,
     * semua dibatalkan dan {@link DataBerubahException} dilempar.
     *
     * @return id peminjaman baru
     */
    int simpan(Peminjaman peminjaman) throws SQLException;

    /** Jumlah buku anggota yang belum dikembalikan. */
    int hitungAktif(int idAnggota) throws SQLException;

    /** True jika anggota masih memegang buku yang jatuh temponya sebelum {@code hariIni}. */
    boolean adaTerlambat(int idAnggota, LocalDate hariIni) throws SQLException;

    /** Buku yang belum dikembalikan anggota, untuk form pengembalian. */
    List<PinjamanAktif> cariAktif(int idAnggota) throws SQLException;

    /** Semua buku yang belum dikembalikan, dari semua anggota. */
    List<PinjamanAktif> semuaAktif() throws SQLException;

    /** Peminjaman dengan tanggal pinjam di antara {@code awal} dan {@code akhir}, termasuk keduanya. */
    List<BarisPeminjaman> laporanPeriode(LocalDate awal, LocalDate akhir) throws SQLException;

    /** Berapa kali setiap judul dipinjam dalam periode, dari yang paling sering. */
    List<BarisBukuDipinjam> laporanBuku(LocalDate awal, LocalDate akhir) throws SQLException;
}