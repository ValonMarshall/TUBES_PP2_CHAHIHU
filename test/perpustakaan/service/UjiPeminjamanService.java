package perpustakaan.service;

import static perpustakaan.service.UjiLogin.ditolak;

import java.time.LocalDate;
import java.util.List;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.DataBerubahException;
import perpustakaan.dao.EksemplarDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;

/** Uji peminjaman (U08 sampai U11, U15, U22). Tanggal data uji relatif ke hari ini. */
public class UjiPeminjamanService {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.now();
        Pengguna petugas = new Pengguna(2, "petugas1", "x", "Petugas Pagi", Peran.PETUGAS, true);
        PeminjamanDaoMysql dao = new PeminjamanDaoMysql();
        PeminjamanService layanan = new PeminjamanService(new AnggotaDaoMysql(), new EksemplarDaoMysql(), dao,
                () -> hariIni);

        int id = layanan.pinjam(petugas, 1, List.of("b002-02", "B003-02"));
        Uji.cek("U09 buku ke-3 siswa diterima", id > 0);
        Uji.sama("U08 status eksemplar tersimpan DIPINJAM", "DIPINJAM",
                DbUji.nilai("SELECT status FROM eksemplar WHERE kode_eksemplar = 'B002-02'"));
        Uji.sama("dua detail tersimpan", 2L, DbUji.nilai("SELECT COUNT(*) FROM detail_peminjaman WHERE id_peminjaman = ?", id));
        Uji.sama("jatuh tempo siswa 7 hari", java.sql.Date.valueOf(hariIni.plusDays(7)),
                DbUji.nilai("SELECT tanggal_jatuh_tempo FROM peminjaman WHERE id_peminjaman = ?", id));
        Uji.sama("petugas pencatat", 2, DbUji.nilai("SELECT id_pengguna FROM peminjaman WHERE id_peminjaman = ?", id));

        long jumlahSebelum = (Long) DbUji.nilai("SELECT COUNT(*) FROM peminjaman");
        ditolak("U10 buku ke-4 siswa ditolak", "Kuota terlampaui. Anggota ini masih meminjam 3 buku, batasnya 3 buku.",
                () -> layanan.pinjam(petugas, 1, List.of("B004-02")));
        Uji.sama("U10 tidak ada peminjaman baru", jumlahSebelum, DbUji.nilai("SELECT COUNT(*) FROM peminjaman"));
        Uji.sama("U10 eksemplar tetap tersedia", "TERSEDIA",
                DbUji.nilai("SELECT status FROM eksemplar WHERE kode_eksemplar = 'B004-02'"));

        ditolak("U11 eksemplar sedang dipinjam", "Eksemplar B003-01 tidak tersedia (status DIPINJAM).",
                () -> layanan.pinjam(petugas, 5, List.of("B003-01")));
        ditolak("eksemplar rusak", "Eksemplar B006-02 tidak tersedia (status RUSAK).",
                () -> layanan.pinjam(petugas, 5, List.of("B006-02")));
        ditolak("U15 anggota dengan denda", "Anggota masih punya denda yang belum lunas. Lunasi dulu sebelum meminjam.",
                () -> layanan.pinjam(petugas, 3, List.of("B004-02")));
        ditolak("U22 anggota memegang buku terlambat",
                "Anggota masih memegang buku yang lewat jatuh tempo. Kembalikan dulu sebelum meminjam.",
                () -> layanan.pinjam(petugas, 2, List.of("B004-02")));
        ditolak("tanpa eksemplar", "Pilih minimal satu eksemplar.", () -> layanan.pinjam(petugas, 4, List.of()));
        ditolak("eksemplar dipilih dua kali", "Eksemplar B004-02 dipilih dua kali.",
                () -> layanan.pinjam(petugas, 4, List.of("B004-02", "b004-02")));
        ditolak("kode tidak ada", "Kode eksemplar X999 tidak ditemukan.", () -> layanan.pinjam(petugas, 4, List.of("X999")));
        ditolak("anggota tidak ada", "Anggota tidak ditemukan.", () -> layanan.pinjam(petugas, 99, List.of("B004-02")));
        ditolak("siswa sekaligus 4 buku", "Kuota terlampaui. Anggota ini masih meminjam 0 buku, batasnya 3 buku.",
                () -> layanan.pinjam(petugas, 4, List.of("B004-02", "B005-02", "B006-01", "B001-01")));
        DbUji.ubah("UPDATE anggota SET status = 'NONAKTIF' WHERE id_anggota = 4");
        ditolak("anggota nonaktif", "Anggota sudah nonaktif dan tidak bisa meminjam.",
                () -> layanan.pinjam(petugas, 4, List.of("B004-02")));

        int idGuru = layanan.pinjam(petugas, 5, List.of("B004-02", "B005-02", "B006-01", "B001-01"));
        Uji.sama("guru boleh 4 buku dan jatuh tempo 14 hari", java.sql.Date.valueOf(hariIni.plusDays(14)),
                DbUji.nilai("SELECT tanggal_jatuh_tempo FROM peminjaman WHERE id_peminjaman = ?", idGuru));

        List<PinjamanAktif> aktif = layanan.pinjamanAktif(1);
        Uji.sama("pinjaman aktif Andi", 3, aktif.size());
        Uji.cek("judul ikut terbaca", aktif.stream().anyMatch(p -> p.judul().equals("Senja di Kota Hujan")));

        long sebelumBentrok = (Long) DbUji.nilai("SELECT COUNT(*) FROM peminjaman");
        Uji.melempar("DAO menolak eksemplar yang sudah dipinjam", DataBerubahException.class,
                () -> dao.simpan(new Peminjaman(0, 6, 2, hariIni, hariIni.plusDays(14),
                        List.of(new DetailPeminjaman(0, 0, 9), new DetailPeminjaman(0, 0, 5)))));
        Uji.sama("transaksi dibatalkan seluruhnya", sebelumBentrok, DbUji.nilai("SELECT COUNT(*) FROM peminjaman"));
        Uji.sama("eksemplar pertama kembali tersedia", "TERSEDIA",
                DbUji.nilai("SELECT status FROM eksemplar WHERE id_eksemplar = 9"));
        Uji.selesai();
    }
}
