package perpustakaan.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import perpustakaan.model.BarisKeterlambatan;
import perpustakaan.model.Pengembalian;

/** Akses data pengembalian buku. */
public interface PengembalianDao {

    /**
     * Dalam satu transaksi: menyimpan setiap pengembalian, mengubah
     * eksemplarnya menjadi TERSEDIA (kondisi BAIK) atau HILANG, menyimpan
     * dendanya, lalu mengubah anggota menjadi DITANGGUHKAN jika ada denda dan
     * statusnya masih AKTIF.
     */
    void simpan(int idAnggota, List<Pengembalian> daftar) throws SQLException;

    /**
     * Buku yang dikembalikan terlambat atau belum kembali melewati jatuh tempo,
     * dihitung sampai {@code hariIni}. {@code kelas} null berarti semua anggota
     * (siswa dan guru); jika diisi, hanya siswa kelas itu.
     */
    List<BarisKeterlambatan> laporanKeterlambatan(String kelas, LocalDate hariIni) throws SQLException;
}