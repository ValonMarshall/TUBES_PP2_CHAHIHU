package perpustakaan.service;

import static perpustakaan.service.UjiLogin.ditolak;

import java.time.LocalDate;
import java.util.List;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.DendaDaoMysql;
import perpustakaan.dao.EksemplarDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.model.DendaTertunggak;
import perpustakaan.model.JenisDenda;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;

/** Uji denda dan pelunasan (U16). */
public class UjiDendaService {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.now();
        Pengguna petugas = new Pengguna(2, "petugas1", "x", "Petugas Pagi", Peran.PETUGAS, true);
        DendaService layanan = new DendaService(new DendaDaoMysql(), () -> hariIni);
        PeminjamanService pinjam = new PeminjamanService(new AnggotaDaoMysql(), new EksemplarDaoMysql(),
                new PeminjamanDaoMysql(), () -> hariIni);
        DbUji.ubah("INSERT INTO denda (id_denda, id_pengembalian, jenis, jumlah) VALUES (3, 1, 'HILANG', 85000)");

        List<DendaTertunggak> rizky = layanan.cariBelumLunas("rizky");
        Uji.sama("dua denda Rizky", 2, rizky.size());
        Uji.sama("judul buku ikut tampil", "Matematika untuk SMA Kelas X", rizky.get(0).judul());
        Uji.cek("jenis denda terbaca", rizky.stream().anyMatch(d -> d.jenis() == JenisDenda.HILANG));
        Uji.sama("cari no induk", 2, layanan.cariBelumLunas("2023100003").size());
        Uji.sama("denda lunas tidak tampil", 0, layanan.cariBelumLunas("Budi").size());

        layanan.lunasi(petugas, 1);
        Uji.sama("tanggal lunas terisi", java.sql.Date.valueOf(hariIni),
                DbUji.nilai("SELECT tanggal_lunas FROM denda WHERE id_denda = 1"));
        Uji.sama("petugas penerima tercatat", 2, DbUji.nilai("SELECT id_pengguna_pelunas FROM denda WHERE id_denda = 1"));
        Uji.sama("masih ada denda, tetap ditangguhkan", "DITANGGUHKAN",
                DbUji.nilai("SELECT status FROM anggota WHERE id_anggota = 3"));
        ditolak("U15 belum boleh meminjam", "Anggota masih punya denda yang belum lunas. Lunasi dulu sebelum meminjam.",
                () -> pinjam.pinjam(petugas, 3, List.of("B004-02")));
        ditolak("denda yang sudah lunas", "Denda ini sudah lunas. Muat ulang daftar denda.", () -> layanan.lunasi(petugas, 1));

        layanan.lunasi(petugas, 3);
        Uji.sama("U16 semua lunas, anggota aktif", "AKTIF", DbUji.nilai("SELECT status FROM anggota WHERE id_anggota = 3"));
        Uji.cek("U16 peminjaman diterima", pinjam.pinjam(petugas, 3, List.of("B004-02")) > 0);
        List<DendaTertunggak> sisa = layanan.cariBelumLunas("");
        Uji.cek("denda tercatat sudah lunas semua", sisa.stream().allMatch(DendaTertunggak::berjalan));
        Uji.sama("denda berjalan: buku belum kembali", 1, sisa.size());
        Uji.sama("denda berjalan milik siswa yang masih memegang buku terlambat", "2024100002", sisa.get(0).noInduk());
        Uji.sama("durasi denda berjalan", 3, sisa.get(0).hariTerlambat());
        Uji.sama("denda berjalan 3 hari x Rp500", 1500, sisa.get(0).jumlah());
        Uji.selesai();
    }
}
