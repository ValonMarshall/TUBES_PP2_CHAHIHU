package perpustakaan.service;

import static perpustakaan.service.UjiLogin.ditolak;

import java.time.LocalDate;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.BukuDaoMysql;
import perpustakaan.dao.EksemplarDaoMysql;
import perpustakaan.model.Buku;
import perpustakaan.model.StatusEksemplar;

/** Uji data buku dan eksemplar (U07, U17, U18). */
public class UjiBukuService {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.of(2026, 12, 15);
        EksemplarDaoMysql eksemplarDao = new EksemplarDaoMysql();
        BukuService layanan = new BukuService(new BukuDaoMysql(), eksemplarDao, () -> hariIni);

        int id = layanan.simpanBaru(new Buku(0, "978-602-111-222-3", " Fisika Dasar ", "Ahmad Fauzi", "Penerbit Pelajar",
                2024, "Pelajaran", 90000));
        Uji.cek("buku baru punya id", id > 0);
        Uji.sama("ISBN disimpan tanpa tanda minus", "9786021112223",
                DbUji.nilai("SELECT isbn FROM buku WHERE id_buku = ?", id));
        Uji.sama("judul dirapikan", "Fisika Dasar", DbUji.nilai("SELECT judul FROM buku WHERE id_buku = ?", id));
        int tanpaIsbn = layanan.simpanBaru(new Buku(0, " ", "Buletin Sekolah", "OSIS", "Sekolah", 2025, "Nonfiksi", 15000));
        Uji.sama("ISBN kosong tersimpan null", null, DbUji.nilai("SELECT isbn FROM buku WHERE id_buku = ?", tanpaIsbn));

        ditolak("U07 tahun terbit tahun depan", "Tahun terbit harus antara 1900 dan 2026.",
                () -> layanan.simpanBaru(new Buku(0, null, "J", "P", "T", 2027, "Fiksi", 1000)));
        Uji.cek("tahun terbit tahun ini diterima",
                layanan.simpanBaru(new Buku(0, null, "Tahun Ini", "P", "T", 2026, "Fiksi", 1000)) > 0);
        ditolak("tahun terbit 1899", "Tahun terbit harus antara 1900 dan 2026.",
                () -> layanan.simpanBaru(new Buku(0, null, "J", "P", "T", 1899, "Fiksi", 1000)));
        ditolak("harga 0", "Harga harus antara Rp1 dan Rp10.000.000.",
                () -> layanan.simpanBaru(new Buku(0, null, "J", "P", "T", 2020, "Fiksi", 0)));
        ditolak("kategori di luar daftar", "Kategori harus salah satu dari: Pelajaran, Fiksi, Nonfiksi, Referensi.",
                () -> layanan.simpanBaru(new Buku(0, null, "J", "P", "T", 2020, "Komik", 1000)));
        ditolak("ISBN bukan 10 atau 13 digit", "ISBN harus 10 atau 13 digit angka.",
                () -> layanan.simpanBaru(new Buku(0, "12345", "J", "P", "T", 2020, "Fiksi", 1000)));
        ditolak("ISBN ganda", "ISBN 9786021112223 sudah dipakai buku lain.",
                () -> layanan.simpanBaru(new Buku(0, "9786021112223", "J", "P", "T", 2020, "Fiksi", 1000)));
        ditolak("judul kosong", "Judul wajib diisi.",
                () -> layanan.simpanBaru(new Buku(0, null, " ", "P", "T", 2020, "Fiksi", 1000)));

        Buku ubah = layanan.cari("Fisika Dasar").get(0);
        ubah.setHarga(95000);
        layanan.ubah(ubah);
        Uji.sama("ubah harga tersimpan", 95000, DbUji.nilai("SELECT harga FROM buku WHERE id_buku = ?", id));

        Uji.sama("U17 cari sebagian judul", 1, layanan.cari("kota hujan").size());
        Uji.sama("cari penulis", 1, layanan.cari("Dewi Kartika").size());
        Uji.sama("U18 cari judul yang tidak ada", 0, layanan.cari("tidak ada judul ini").size());

        int idEks = layanan.tambahEksemplar(id, " b007-01 ", "R-A3");
        Uji.sama("kode eksemplar huruf besar", "B007-01",
                DbUji.nilai("SELECT kode_eksemplar FROM eksemplar WHERE id_eksemplar = ?", idEks));
        Uji.sama("eksemplar baru tersedia", "TERSEDIA",
                DbUji.nilai("SELECT status FROM eksemplar WHERE id_eksemplar = ?", idEks));
        ditolak("kode eksemplar ganda", "Kode eksemplar B007-01 sudah dipakai.", () -> layanan.tambahEksemplar(id, "B007-01", "R-A3"));
        ditolak("rak kosong", "Lokasi rak wajib diisi.", () -> layanan.tambahEksemplar(id, "B007-02", " "));
        Uji.sama("eksemplar per buku", 1, layanan.eksemplarDariBuku(id).size());

        layanan.tandaiRusak(idEks);
        Uji.sama("tandai rusak", StatusEksemplar.RUSAK, eksemplarDao.cariKode("B007-01").orElseThrow().getStatus());
        layanan.perbaiki(idEks);
        Uji.sama("perbaiki", StatusEksemplar.TERSEDIA, eksemplarDao.cariKode("B007-01").orElseThrow().getStatus());
        ditolak("eksemplar dipinjam tidak bisa ditandai rusak",
                "Eksemplar B003-01 berstatus DIPINJAM, tidak bisa diubah menjadi RUSAK", () -> layanan.tandaiRusak(5));
        Uji.selesai();
    }
}
