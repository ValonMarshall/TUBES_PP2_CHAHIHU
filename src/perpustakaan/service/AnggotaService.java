package perpustakaan.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import perpustakaan.dao.AnggotaDao;
import perpustakaan.dao.DendaDao;
import perpustakaan.dao.PeminjamanDao;
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;

/** Proses 1: pendaftaran dan pengelolaan anggota. */
public class AnggotaService {

    private final AnggotaDao anggotaDao;
    private final PeminjamanDao peminjamanDao;
    private final DendaDao dendaDao;

    public AnggotaService(AnggotaDao anggotaDao, PeminjamanDao peminjamanDao, DendaDao dendaDao) {
        this.anggotaDao = anggotaDao;
        this.peminjamanDao = peminjamanDao;
        this.dendaDao = dendaDao;
    }

    /** Mendaftarkan anggota baru berstatus aktif. Mengembalikan id barunya. */
    public int daftar(Anggota a) throws ValidasiException, SQLException {
        periksa(a, 0);
        return anggotaDao.simpan(a);
    }

    /** Mengubah data anggota. Status tidak berubah lewat method ini. */
    public void ubah(Anggota a) throws ValidasiException, SQLException {
        Anggota lama = cariId(a.getIdAnggota());
        periksa(a, a.getIdAnggota());
        if (lama.getJenis() != a.getJenis()) {
            throw new ValidasiException("Jenis anggota tidak bisa diubah. Daftarkan sebagai anggota baru.");
        }
        a.setStatusDariDatabase(lama.getStatus());
        anggotaDao.ubah(a);
    }

    public void nonaktifkan(int idAnggota) throws ValidasiException, SQLException {
        Anggota a = cariId(idAnggota);
        if (peminjamanDao.hitungAktif(idAnggota) > 0) {
            throw new ValidasiException("Anggota masih meminjam buku, jadi belum bisa dinonaktifkan.");
        }
        if (dendaDao.adaBelumLunas(idAnggota)) {
            throw new ValidasiException("Anggota masih punya denda, jadi belum bisa dinonaktifkan.");
        }
        a.nonaktifkan();
        anggotaDao.ubah(a);
    }

    public void aktifkanKembali(int idAnggota) throws ValidasiException, SQLException {
        Anggota a = cariId(idAnggota);
        if (a.getStatus() == StatusAnggota.DITANGGUHKAN) {
            throw new ValidasiException("Anggota ditangguhkan aktif kembali setelah dendanya lunas.");
        }
        a.aktifkan();
        anggotaDao.ubah(a);
    }

    /** Pencarian anggota dari database berdasarkan nama atau no induk (F5). */
    public List<Anggota> cari(String kataKunci) throws SQLException {
        return anggotaDao.cari(kataKunci);
    }

    /** Mencari satu anggota dengan no induk yang persis sama, untuk form transaksi. */
    public Anggota cariNoInduk(String noInduk) throws ValidasiException, SQLException {
        String bersih = Validasi.wajib(noInduk, "No induk", 20);
        return anggotaDao.cariNoInduk(bersih)
                .orElseThrow(() -> new ValidasiException("Anggota dengan no induk " + bersih + " tidak ditemukan."));
    }

    public List<String> daftarKelas() throws SQLException {
        return anggotaDao.daftarKelas();
    }

    private Anggota cariId(int idAnggota) throws ValidasiException, SQLException {
        return anggotaDao.cariId(idAnggota)
                .orElseThrow(() -> new ValidasiException("Anggota tidak ditemukan. Muat ulang daftar anggota."));
    }

    /** Memeriksa dan merapikan isian. Dipakai saat daftar dan ubah. */
    private void periksa(Anggota a, int kecualiId) throws ValidasiException, SQLException {
        String noInduk = a.getNoInduk() == null ? "" : a.getNoInduk().trim();
        if (a instanceof Siswa && !noInduk.matches("\\d{10}")) {
            throw new ValidasiException("NIS siswa harus 10 digit angka.");
        }
        if (a instanceof Guru && !noInduk.matches("\\d{18}")) {
            throw new ValidasiException("NIP guru harus 18 digit angka.");
        }
        a.setNoInduk(noInduk);
        a.setNama(Validasi.wajib(a.getNama(), "Nama", 100));
        a.setEmail(Validasi.email(a.getEmail()));
        if (a instanceof Siswa s) {
            String kelas = s.getKelas() == null ? "" : s.getKelas().trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
            if (!kelas.matches("(X|XI|XII) [A-Z]{2,10} \\d{1,2}")) {
                throw new ValidasiException("Kelas harus seperti \"XI IPA 2\": X, XI, atau XII, jurusan, lalu nomor.");
            }
            s.setKelas(kelas);
        }
        if (anggotaDao.adaNoInduk(noInduk, kecualiId)) {
            throw new ValidasiException("No induk " + noInduk + " sudah terdaftar.");
        }
    }
}
