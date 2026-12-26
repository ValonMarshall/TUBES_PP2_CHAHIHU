package perpustakaan.service;

import static perpustakaan.service.UjiLogin.ditolak;

import java.util.List;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.DendaDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;

/** Uji pendaftaran anggota (U04 sampai U06) dan pencarian anggota. */
public class UjiAnggotaService {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        AnggotaDaoMysql dao = new AnggotaDaoMysql();
        AnggotaService layanan = new AnggotaService(dao, new PeminjamanDaoMysql(), new DendaDaoMysql());

        int id = layanan.daftar(new Siswa(0, " 2025100001 ", " Dewi Anggraini ", "dewi@contoh.sch.id", "xi ipa 2"));
        Anggota baru = dao.cariNoInduk("2025100001").orElseThrow();
        Uji.sama("U04 siswa tersimpan dengan id", id, baru.getIdAnggota());
        Uji.cek("U04 dibaca ulang sebagai Siswa", baru instanceof Siswa);
        Uji.sama("U04 status aktif", StatusAnggota.AKTIF, baru.getStatus());
        Uji.sama("U04 batas pinjam 3", 3, baru.getBatasPinjam());
        Uji.sama("nama dirapikan", "Dewi Anggraini", baru.getNama());
        Uji.sama("kelas ditulis huruf besar", "XI IPA 2", ((Siswa) baru).getKelas());

        layanan.daftar(new Guru(0, "198702022012012003", "Rina Marlina", null));
        Anggota guru = dao.cariNoInduk("198702022012012003").orElseThrow();
        Uji.cek("guru dibaca ulang sebagai Guru", guru instanceof Guru);
        Uji.sama("email kosong tersimpan null", null, guru.getEmail());

        ditolak("U05 no induk ganda", "No induk 2024100001 sudah terdaftar.",
                () -> layanan.daftar(new Siswa(0, "2024100001", "Andi Lain", null, "X IPA 1")));
        ditolak("U06 format email salah", "Format email salah, contoh: nama@sekolah.sch.id.",
                () -> layanan.daftar(new Siswa(0, "2025100002", "Budi", "budi@", "X IPA 1")));
        ditolak("nama kosong", "Nama wajib diisi.", () -> layanan.daftar(new Siswa(0, "2025100002", " ", null, "X IPA 1")));
        ditolak("NIS bukan 10 digit", "NIS siswa harus 10 digit angka.",
                () -> layanan.daftar(new Siswa(0, "12345", "Budi", null, "X IPA 1")));
        ditolak("NIP bukan 18 digit", "NIP guru harus 18 digit angka.",
                () -> layanan.daftar(new Guru(0, "2025100002", "Budi", null)));
        ditolak("format kelas salah", "Kelas harus seperti \"XI IPA 2\": X, XI, atau XII, jurusan, lalu nomor.",
                () -> layanan.daftar(new Siswa(0, "2025100002", "Budi", null, "kelas 10")));

        Siswa ubah = (Siswa) dao.cariNoInduk("2025100001").orElseThrow();
        ubah.setNama("Dewi A.");
        ubah.setKelas("XII IPA 2");
        layanan.ubah(ubah);
        Uji.sama("ubah tersimpan", "XII IPA 2", ((Siswa) dao.cariNoInduk("2025100001").orElseThrow()).getKelas());
        Siswa bentrok = (Siswa) dao.cariNoInduk("2025100001").orElseThrow();
        bentrok.setNoInduk("2024100002");
        ditolak("ubah ke no induk milik orang lain", "No induk 2024100002 sudah terdaftar.", () -> layanan.ubah(bentrok));

        Uji.sama("cari nama sebagian", 1, layanan.cari("aini").size());
        Uji.sama("cari dengan petik", 1, layanan.cari("Nur'aini").size());
        Uji.sama("cari no induk", 1, layanan.cari("2023100003").size());
        Uji.sama("cari kosong menampilkan semua", 8, layanan.cari("").size());
        Uji.sama("cari tidak ada", 0, layanan.cari("zzz").size());
        Uji.sama("cari % tidak dianggap wildcard", 0, layanan.cari("%").size());
        Uji.sama("cari no induk persis", "Rizky Maulana", layanan.cariNoInduk(" 2023100003 ").getNama());
        ditolak("no induk tidak terdaftar", "Anggota dengan no induk 999 tidak ditemukan.", () -> layanan.cariNoInduk("999"));
        ditolak("no induk kosong", "No induk wajib diisi.", () -> layanan.cariNoInduk(" "));
        Uji.sama("daftar kelas", List.of("X IPA 1", "XI IPS 2", "XII IPA 2"), layanan.daftarKelas());

        ditolak("nonaktif ditolak jika masih meminjam", "Anggota masih meminjam buku, jadi belum bisa dinonaktifkan.",
                () -> layanan.nonaktifkan(1));
        ditolak("nonaktif ditolak jika ada denda", "Anggota masih punya denda, jadi belum bisa dinonaktifkan.",
                () -> layanan.nonaktifkan(3));
        layanan.nonaktifkan(4);
        Uji.sama("anggota nonaktif", StatusAnggota.NONAKTIF, dao.cariNoInduk("2023100004").orElseThrow().getStatus());
        layanan.aktifkanKembali(4);
        Uji.sama("anggota aktif kembali", StatusAnggota.AKTIF, dao.cariNoInduk("2023100004").orElseThrow().getStatus());
        ditolak("aktifkan anggota ditangguhkan lewat menu anggota", "Anggota ditangguhkan aktif kembali setelah dendanya lunas.",
                () -> layanan.aktifkanKembali(3));
        Uji.selesai();
    }
}
