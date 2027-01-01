package perpustakaan.view;

import java.time.LocalDate;
import java.util.function.Supplier;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.BukuDaoMysql;
import perpustakaan.dao.DendaDaoMysql;
import perpustakaan.dao.EksemplarDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.dao.PengembalianDaoMysql;
import perpustakaan.dao.PenggunaDaoMysql;
import perpustakaan.report.LaporanService;
import perpustakaan.service.AnggotaService;
import perpustakaan.service.BukuService;
import perpustakaan.service.DendaService;
import perpustakaan.service.LoginService;
import perpustakaan.service.PeminjamanService;
import perpustakaan.service.PengembalianService;
import perpustakaan.service.PenggunaService;

/** Kumpulan service yang dipakai form. Dibuat sekali di {@code Main}. */
public record Layanan(LoginService login, PenggunaService pengguna, AnggotaService anggota, BukuService buku,
        PeminjamanService peminjaman, PengembalianService pengembalian, DendaService denda, LaporanService laporan) {

    /** Semua service memakai DAO MySQL dan tanggal dari {@code hariIni}. */
    public static Layanan mysql(Supplier<LocalDate> hariIni) {
        PenggunaDaoMysql penggunaDao = new PenggunaDaoMysql();
        AnggotaDaoMysql anggotaDao = new AnggotaDaoMysql();
        EksemplarDaoMysql eksemplarDao = new EksemplarDaoMysql();
        PeminjamanDaoMysql peminjamanDao = new PeminjamanDaoMysql();
        PengembalianDaoMysql pengembalianDao = new PengembalianDaoMysql();
        DendaDaoMysql dendaDao = new DendaDaoMysql();
        return new Layanan(new LoginService(penggunaDao), new PenggunaService(penggunaDao),
                new AnggotaService(anggotaDao, peminjamanDao, dendaDao),
                new BukuService(new BukuDaoMysql(), eksemplarDao, hariIni),
                new PeminjamanService(anggotaDao, eksemplarDao, peminjamanDao, hariIni),
                new PengembalianService(anggotaDao, peminjamanDao, pengembalianDao, hariIni),
                new DendaService(dendaDao, hariIni),
                new LaporanService(peminjamanDao, pengembalianDao, anggotaDao, hariIni));
    }
}
