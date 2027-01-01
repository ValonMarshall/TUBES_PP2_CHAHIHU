package perpustakaan.report;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.dao.PengembalianDao;
import perpustakaan.service.ValidasiException;

/** Menyusun data laporan dari database (F6). */
public class LaporanService {

    private final PeminjamanDao peminjamanDao;
    private final PengembalianDao pengembalianDao;
    private final AnggotaDao anggotaDao;
    private final Supplier<LocalDate> hariIni;

    public LaporanService(PeminjamanDao peminjamanDao, PengembalianDao pengembalianDao, AnggotaDao anggotaDao,
            Supplier<LocalDate> hariIni) {
        this.peminjamanDao = peminjamanDao;
        this.pengembalianDao = pengembalianDao;
        this.anggotaDao = anggotaDao;
        this.hariIni = hariIni;
    }

    public LaporanPeminjaman peminjaman(LocalDate awal, LocalDate akhir) throws ValidasiException, SQLException {
        periksaPeriode(awal, akhir);
        return new LaporanPeminjaman(awal, akhir, peminjamanDao.laporanPeriode(awal, akhir));
    }

    /** Laporan 3: buku yang dipinjam dalam periode, kategori yang paling sering, dan totalnya. */
    public LaporanBuku buku(LocalDate awal, LocalDate akhir) throws ValidasiException, SQLException {
        periksaPeriode(awal, akhir);
        return new LaporanBuku(awal, akhir, peminjamanDao.laporanBuku(awal, akhir));
    }

    private static void periksaPeriode(LocalDate awal, LocalDate akhir) throws ValidasiException {
        if (awal == null || akhir == null) {
            throw new ValidasiException("Tanggal awal dan tanggal akhir wajib diisi.");
        }
        if (awal.isAfter(akhir)) {
            throw new ValidasiException("Tanggal awal tidak boleh setelah tanggal akhir.");
        }
    }

    /** {@code kelas} null berarti semua anggota (siswa dan guru). */
    public LaporanKeterlambatan keterlambatan(String kelas) throws SQLException {
        return new LaporanKeterlambatan(kelas, pengembalianDao.laporanKeterlambatan(kelas, hariIni.get()));
    }

    public List<String> daftarKelas() throws SQLException {
        return anggotaDao.daftarKelas();
    }
}
