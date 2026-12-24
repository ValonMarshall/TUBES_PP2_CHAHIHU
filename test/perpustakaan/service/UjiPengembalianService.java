package perpustakaan.service;


import static perpustakaan.service.UjiLogin.ditolak;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.EksemplarDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.dao.PengembalianDaoMysql;
import perpustakaan.model.KondisiKembali;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengembalian;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;


/** Uji pengembalian (U12, U13, U14, U23). Tanggal kembali diatur lewat pemasok tanggal. */
public class UjiPengembalianService {


    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.now();
        LocalDate[] tanggal = {hariIni};
        Pengguna petugas = new Pengguna(2, "petugas1", "x", "Petugas Pagi", Peran.PETUGAS, true);
        PeminjamanDaoMysql peminjamanDao = new PeminjamanDaoMysql();
        AnggotaDaoMysql anggotaDao = new AnggotaDaoMysql();
        PengembalianDaoMysql dao = new PengembalianDaoMysql();
        PeminjamanService pinjam = new PeminjamanService(anggotaDao, new EksemplarDaoMysql(), peminjamanDao,
                () -> hariIni);
        PengembalianService layanan = new PengembalianService(anggotaDao, peminjamanDao, dao, () -> tanggal[0]);


        pinjam.pinjam(petugas, 4, List.of("B004-02", "B005-01"));
        List<PinjamanAktif> aktif = layanan.pinjamanAktif(4);
        int detailTepat = cari(aktif, "B004-02");
        int detailTelat = cari(aktif, "B005-01");


        tanggal[0] = hariIni.plusDays(7);
        Uji.sama("U12 kembali tepat jatuh tempo, denda 0", 0,
                layanan.kembalikan(petugas, 4, Map.of(detailTepat, KondisiKembali.BAIK)));
        Uji.sama("U12 eksemplar tersedia lagi", "TERSEDIA", status("B004-02"));
        Uji.sama("U12 anggota tetap aktif", "AKTIF", statusAnggota(4));


        tanggal[0] = hariIni.plusDays(8);
        Uji.sama("U13 siswa terlambat 1 hari, denda 500", 500,
                layanan.kembalikan(petugas, 4, Map.of(detailTelat, KondisiKembali.BAIK)));
        Uji.sama("U13 denda tercatat", 500, DbUji.nilai("SELECT jumlah FROM denda d JOIN pengembalian k "
                + "USING(id_pengembalian) WHERE k.id_detail = ? AND d.jenis = 'TERLAMBAT'", detailTelat));
        Uji.sama("U13 anggota ditangguhkan", "DITANGGUHKAN", statusAnggota(4));
        ditolak("U13 anggota tidak bisa meminjam dulu",
                "Anggota masih punya denda yang belum lunas. Lunasi dulu sebelum meminjam.",
                () -> pinjam.pinjam(petugas, 4, List.of("B004-02")));


        tanggal[0] = hariIni;
        pinjam.pinjam(petugas, 5, List.of("B006-01"));
        tanggal[0] = hariIni.plusDays(15);
        Uji.sama("U14 guru terlambat 1 hari, denda 1000", 1000,
                layanan.kembalikan(petugas, 5, Map.of(cari(layanan.pinjamanAktif(5), "B006-01"), KondisiKembali.BAIK)));


        DbUji.ubah("UPDATE buku SET harga = 75000 WHERE id_buku = 3");
        tanggal[0] = hariIni;
        Uji.sama("U23 buku hilang sebelum jatuh tempo, ganti harga buku", 75000,
                layanan.kembalikan(petugas, 1, Map.of(cari(layanan.pinjamanAktif(1), "B003-01"), KondisiKembali.HILANG)));
        Uji.sama("U23 eksemplar hilang", "HILANG", status("B003-01"));
        Uji.sama("U23 hanya satu denda", 1L, DbUji.nilai("SELECT COUNT(*) FROM denda d JOIN pengembalian k "
                + "USING(id_pengembalian) WHERE k.id_detail = 1"));
        Uji.sama("U23 anggota ditangguhkan", "DITANGGUHKAN", statusAnggota(1));


        Uji.sama("hilang dan terlambat 3 hari: 58000 + 1500", 59500,
                layanan.kembalikan(petugas, 2, Map.of(cari(layanan.pinjamanAktif(2), "B004-01"), KondisiKembali.HILANG)));
        Uji.sama("dua baris denda", 2L, DbUji.nilai("SELECT COUNT(*) FROM denda d JOIN pengembalian k "
                + "USING(id_pengembalian) WHERE k.id_detail = 2"));


        ditolak("tidak ada buku dipilih", "Pilih minimal satu buku yang dikembalikan.",
                () -> layanan.kembalikan(petugas, 4, Map.of()));
        ditolak("buku milik anggota lain", "Buku yang dipilih bukan pinjaman aktif anggota ini.",
                () -> layanan.kembalikan(petugas, 6, Map.of(detailTepat, KondisiKembali.BAIK)));
        Uji.melempar("DAO menolak pengembalian ganda", DataBerubahException.class,
                () -> dao.simpan(4, List.of(new Pengembalian(0, detailTepat, 2, hariIni, KondisiKembali.BAIK, List.of()))));
        Uji.selesai();
    }


    private static int cari(List<PinjamanAktif> daftar, String kode) {
        return daftar.stream().filter(p -> p.kodeEksemplar().equals(kode)).findFirst().orElseThrow().idDetail();
    }


    private static Object status(String kode) throws Exception {
        return DbUji.nilai("SELECT status FROM eksemplar WHERE kode_eksemplar = ?", kode);
    }


    private static Object statusAnggota(int id) throws Exception {
        return DbUji.nilai("SELECT status FROM anggota WHERE id_anggota = ?", id);
    }
}
