package perpustakaan.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import perpustakaan.dao.BukuDao;
import perpustakaan.dao.EksemplarDao;
import perpustakaan.model.Buku;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;

/** Data buku dan eksemplar, termasuk pencarian buku (F5). */
public class BukuService {

    private static final int HARGA_MAKS = 10_000_000;

    private final BukuDao bukuDao;
    private final EksemplarDao eksemplarDao;
    private final Supplier<LocalDate> hariIni;

    public BukuService(BukuDao bukuDao, EksemplarDao eksemplarDao, Supplier<LocalDate> hariIni) {
        this.bukuDao = bukuDao;
        this.eksemplarDao = eksemplarDao;
        this.hariIni = hariIni;
    }

    public int simpanBaru(Buku b) throws ValidasiException, SQLException {
        periksa(b, 0);
        return bukuDao.simpan(b);
    }

    public void ubah(Buku b) throws ValidasiException, SQLException {
        periksa(b, b.getIdBuku());
        bukuDao.ubah(b);
    }

    /** Pencarian buku dari database berdasarkan judul, penulis, atau ISBN (F5). */
    public List<Buku> cari(String kataKunci) throws SQLException {
        return bukuDao.cari(kataKunci);
    }

    public List<Eksemplar> eksemplarDariBuku(int idBuku) throws SQLException {
        return eksemplarDao.cariPerBuku(idBuku);
    }

    /** Menambah salinan fisik baru berstatus tersedia. Mengembalikan id-nya. */
    public int tambahEksemplar(int idBuku, String kode, String lokasiRak) throws ValidasiException, SQLException {
        String kodeBersih = Validasi.wajib(kode, "Kode eksemplar", 30).toUpperCase(Locale.ROOT);
        String rak = Validasi.wajib(lokasiRak, "Lokasi rak", 30);
        if (eksemplarDao.adaKode(kodeBersih, 0)) {
            throw new ValidasiException("Kode eksemplar " + kodeBersih + " sudah dipakai.");
        }
        return eksemplarDao.simpan(new Eksemplar(0, idBuku, kodeBersih, rak, StatusEksemplar.TERSEDIA));
    }

    public void tandaiRusak(int idEksemplar) throws ValidasiException, SQLException {
        Eksemplar e = cariEksemplar(idEksemplar);
        try {
            e.tandaiRusak();
        } catch (IllegalStateException ex) {
            throw new ValidasiException(ex.getMessage());
        }
        eksemplarDao.ubahStatus(idEksemplar, e.getStatus());
    }

    public void perbaiki(int idEksemplar) throws ValidasiException, SQLException {
        Eksemplar e = cariEksemplar(idEksemplar);
        try {
            e.perbaiki();
        } catch (IllegalStateException ex) {
            throw new ValidasiException(ex.getMessage());
        }
        eksemplarDao.ubahStatus(idEksemplar, e.getStatus());
    }

    private Eksemplar cariEksemplar(int idEksemplar) throws ValidasiException, SQLException {
        return eksemplarDao.cariId(idEksemplar)
                .orElseThrow(() -> new ValidasiException("Eksemplar tidak ditemukan. Muat ulang daftar eksemplar."));
    }

    private void periksa(Buku b, int kecualiId) throws ValidasiException, SQLException {
        String isbn = b.getIsbn() == null ? "" : b.getIsbn().replace("-", "").trim();
        if (!isbn.isEmpty() && !isbn.matches("\\d{10}|\\d{13}")) {
            throw new ValidasiException("ISBN harus 10 atau 13 digit angka.");
        }
        b.setIsbn(isbn.isEmpty() ? null : isbn);
        b.setJudul(Validasi.wajib(b.getJudul(), "Judul", 200));
        b.setPenulis(Validasi.wajib(b.getPenulis(), "Penulis", 100));
        b.setPenerbit(Validasi.wajib(b.getPenerbit(), "Penerbit", 100));
        int tahunIni = hariIni.get().getYear();
        if (b.getTahunTerbit() < 1900 || b.getTahunTerbit() > tahunIni) {
            throw new ValidasiException("Tahun terbit harus antara 1900 dan " + tahunIni + ".");
        }
        if (!Buku.KATEGORI.contains(b.getKategori())) {
            throw new ValidasiException("Kategori harus salah satu dari: " + String.join(", ", Buku.KATEGORI) + ".");
        }
        if (b.getHarga() < 1 || b.getHarga() > HARGA_MAKS) {
            throw new ValidasiException("Harga harus antara Rp1 dan Rp10.000.000.");
        }
        if (bukuDao.adaIsbn(b.getIsbn(), kecualiId)) {
            throw new ValidasiException("ISBN " + b.getIsbn() + " sudah dipakai buku lain.");
        }
    }
}
