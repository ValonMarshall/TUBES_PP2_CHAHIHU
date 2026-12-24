package perpustakaan.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.DendaDao;
import perpustakaan.model.DendaTertunggak;
import perpustakaan.model.Pengguna;

/** Proses 4: pembayaran denda. Denda dibayar penuh per baris. */
public class DendaService {

    private final DendaDao dendaDao;
    private final Supplier<LocalDate> hariIni;

    public DendaService(DendaDao dendaDao, Supplier<LocalDate> hariIni) {
        this.dendaDao = dendaDao;
        this.hariIni = hariIni;
    }

    /**
     * Denda tercatat yang belum lunas, ditambah denda berjalan untuk buku yang
     * lewat jatuh tempo dan belum dikembalikan. Diurutkan per nama anggota.
     */
    public List<DendaTertunggak> cariBelumLunas(String kataKunci) throws SQLException {
        List<DendaTertunggak> hasil = new ArrayList<>(dendaDao.cariBelumLunas(kataKunci));
        hasil.addAll(dendaDao.cariBerjalan(kataKunci, hariIni.get()));
        // Denda satu anggota harus berdampingan agar tabel bisa menulis No Induk dan Nama sekali saja.
        hasil.sort(Comparator.comparing(DendaTertunggak::namaAnggota).thenComparing(DendaTertunggak::noInduk));
        return hasil;
    }

    /** Melunasi satu denda. Anggota aktif kembali jika semua dendanya sudah lunas. */
    public void lunasi(Pengguna petugas, int idDenda) throws ValidasiException, SQLException {
        try {
            dendaDao.lunasi(idDenda, petugas.getIdPengguna(), hariIni.get());
        } catch (DataBerubahException e) {
            throw new ValidasiException(e.getMessage());
        }
    }
}
