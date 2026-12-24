package perpustakaan.service;


import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.dao.PengembalianDao;
import perpustakaan.model.Anggota;
import perpustakaan.model.Denda;
import perpustakaan.model.JenisDenda;
import perpustakaan.model.KondisiKembali;
import perpustakaan.model.Pengembalian;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;


/** Proses 3: pengembalian buku, termasuk buku hilang. */
public class PengembalianService {


    private final AnggotaDao anggotaDao;
    private final PeminjamanDao peminjamanDao;
    private final PengembalianDao pengembalianDao;
    private final Supplier<LocalDate> hariIni;


    public PengembalianService(AnggotaDao anggotaDao, PeminjamanDao peminjamanDao, PengembalianDao pengembalianDao,
            Supplier<LocalDate> hariIni) {
        this.anggotaDao = anggotaDao;
        this.peminjamanDao = peminjamanDao;
        this.pengembalianDao = pengembalianDao;
        this.hariIni = hariIni;
    }


    public List<PinjamanAktif> pinjamanAktif(int idAnggota) throws SQLException {
        return peminjamanDao.cariAktif(idAnggota);
    }


    /** Semua buku yang sedang dipinjam, dari semua anggota. */
    public List<PinjamanAktif> semuaPinjamanAktif() throws SQLException {
        return peminjamanDao.semuaAktif();
    }


    /**
     * Denda untuk satu buku jika dikembalikan hari ini: denda terlambat
     * (hari terlambat x tarif anggota) dan, jika hilang, ganti rugi seharga buku.
     */
    public List<Denda> hitungDenda(Anggota anggota, PinjamanAktif pinjaman, KondisiKembali kondisi) {
        List<Denda> hasil = new ArrayList<>();
        long hari = ChronoUnit.DAYS.between(pinjaman.tanggalJatuhTempo(), hariIni.get());
        if (hari > 0) {
            hasil.add(new Denda(0, 0, JenisDenda.TERLAMBAT, anggota.hitungDenda((int) hari), null, null));
        }
        if (kondisi == KondisiKembali.HILANG) {
            hasil.add(new Denda(0, 0, JenisDenda.HILANG, pinjaman.hargaBuku(), null, null));
        }
        return hasil;
    }


    /**
     * Mencatat pengembalian buku yang dipilih (id detail dan kondisinya).
     *
     * @return total denda yang tercatat
     */
    public int kembalikan(Pengguna petugas, int idAnggota, Map<Integer, KondisiKembali> pilihan)
            throws ValidasiException, SQLException {
        if (pilihan.isEmpty()) {
            throw new ValidasiException("Pilih minimal satu buku yang dikembalikan.");
        }
        Anggota anggota = anggotaDao.cariId(idAnggota)
                .orElseThrow(() -> new ValidasiException("Anggota tidak ditemukan."));
        List<Pengembalian> daftar = new ArrayList<>();
        int total = 0;
        for (PinjamanAktif p : peminjamanDao.cariAktif(idAnggota)) {
            KondisiKembali kondisi = pilihan.get(p.idDetail());
            if (kondisi != null) {
                List<Denda> denda = hitungDenda(anggota, p, kondisi);
                total += denda.stream().mapToInt(Denda::getJumlah).sum();
                daftar.add(new Pengembalian(0, p.idDetail(), petugas.getIdPengguna(), hariIni.get(), kondisi, denda));
            }
        }
        if (daftar.size() != pilihan.size()) {
            throw new ValidasiException("Buku yang dipilih bukan pinjaman aktif anggota ini.");
        }
        try {
            pengembalianDao.simpan(idAnggota, daftar);
        } catch (DataBerubahException e) {
            throw new ValidasiException(e.getMessage());
        }
        return total;
    }
}
