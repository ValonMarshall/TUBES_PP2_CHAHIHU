package perpustakaan.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.dao.PeminjamanDao;

import perpustakaan.model.Anggota;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;
import perpustakaan.model.StatusAnggota;
import perpustakaan.model.StatusEksemplar;

/** Proses 2: peminjaman buku. */
public class PeminjamanService {

    private final AnggotaDao anggotaDao;
    private final EksemplarDao eksemplarDao;
    private final PeminjamanDao peminjamanDao;
    private final Supplier<LocalDate> hariIni;

    public PeminjamanService(
            AnggotaDao anggotaDao,
            EksemplarDao eksemplarDao,
            PeminjamanDao peminjamanDao,
            Supplier<LocalDate> hariIni) {

        this.anggotaDao = anggotaDao;
        this.eksemplarDao = eksemplarDao;
        this.peminjamanDao = peminjamanDao;
        this.hariIni = hariIni;
    }

    /**
     * Mencatat peminjaman beberapa eksemplar oleh satu anggota.
     * Tanggal pinjam adalah hari ini, jatuh tempo mengikuti
     * lama pinjam anggota.
     *
     * @return id peminjaman baru
     */
    public int pinjam(
            Pengguna petugas,
            int idAnggota,
            List<String> kodeEksemplar)
            throws ValidasiException, SQLException {

        Anggota anggota = anggotaDao.cariId(idAnggota)
                .orElseThrow(() -> new ValidasiException(
                        "Anggota tidak ditemukan."
                ));

        if (anggota.getStatus() == StatusAnggota.NONAKTIF) {
            throw new ValidasiException(
                    "Anggota sudah nonaktif dan tidak bisa meminjam."
            );
        }

        // TODO 4: Menolak anggota yang ditangguhkan
        if (anggota.getStatus() == StatusAnggota.DITANGGUHKAN) {
            throw new ValidasiException(
                    "Anggota masih punya denda yang belum lunas. "
                    + "Lunasi dulu sebelum meminjam."
            );
        }

        LocalDate tanggal = hariIni.get();

        if (peminjamanDao.adaTerlambat(idAnggota, tanggal)) {
            throw new ValidasiException(
                    "Anggota masih memegang buku yang lewat jatuh tempo. "
                    + "Kembalikan dulu sebelum meminjam."
            );
        }

        Set<String> kode = new LinkedHashSet<>();

        for (String k : kodeEksemplar) {
            String bersih = k == null
                    ? ""
                    : k.trim().toUpperCase(Locale.ROOT);

            if (!kode.add(bersih)) {
                throw new ValidasiException(
                        "Eksemplar " + bersih + " dipilih dua kali."
                );
            }
        }

        if (kode.isEmpty()) {
            throw new ValidasiException(
                    "Pilih minimal satu eksemplar."
            );
        }

        int sedangDipinjam = peminjamanDao.hitungAktif(idAnggota);

        // TODO 5: Memeriksa batas peminjaman
        if (sedangDipinjam + kode.size() > anggota.getBatasPinjam()) {
            throw new ValidasiException(
                    "Kuota terlampaui. Anggota ini masih meminjam "
                    + sedangDipinjam
                    + " buku, batasnya "
                    + anggota.getBatasPinjam()
                    + " buku."
            );
        }

        List<DetailPeminjaman> detail = new ArrayList<>();

        for (String k : kode) {
            detail.add(
                    new DetailPeminjaman(
                            0,
                            0,
                            cariTersedia(k).getIdEksemplar()
                    )
            );
        }

        // TODO 6: Menghitung tanggal jatuh tempo
        LocalDate jatuhTempo =
                tanggal.plusDays(anggota.getLamaPinjam());

        Peminjaman p = new Peminjaman(
                0,
                idAnggota,
                petugas.getIdPengguna(),
                tanggal,
                jatuhTempo,
                detail
        );

        try {
            return peminjamanDao.simpan(p);
        } catch (DataBerubahException e) {
            throw new ValidasiException(e.getMessage());
        }
    }

    /**
     * Memeriksa satu kode eksemplar sebelum
     * dimasukkan ke daftar pinjam di form.
     */
    public Eksemplar cariTersedia(String kode)
            throws ValidasiException, SQLException {

        String bersih = kode == null
                ? ""
                : kode.trim().toUpperCase(Locale.ROOT);

        Eksemplar e = eksemplarDao.cariKode(bersih)
                .orElseThrow(() -> new ValidasiException(
                        "Kode eksemplar "
                        + bersih
                        + " tidak ditemukan."
                ));

        // TODO 1: Memeriksa status eksemplar
        if (e.getStatus() != StatusEksemplar.TERSEDIA) {
            throw new ValidasiException(
                    "Eksemplar "
                    + bersih
                    + " tidak tersedia (status "
                    + e.getStatus()
                    + ")."
            );
        }

        return e;
    }

    /**
     * Mengambil daftar buku yang belum
     * dikembalikan oleh satu anggota.
     */
    public List<PinjamanAktif> pinjamanAktif(int idAnggota)
            throws SQLException {

        // TODO 2: Pinjaman aktif satu anggota
        return peminjamanDao.cariAktif(idAnggota);
    }

    /**
     * Mengambil semua buku yang belum
     * dikembalikan dari seluruh anggota.
     */
    public List<PinjamanAktif> semuaPinjamanAktif()
            throws SQLException {

        // TODO 3: Semua pinjaman aktif
        return peminjamanDao.semuaAktif();
    }
}