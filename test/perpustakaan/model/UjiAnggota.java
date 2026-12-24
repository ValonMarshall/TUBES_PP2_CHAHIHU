package perpustakaan.model;

import java.util.List;
import perpustakaan.Uji;

/** Uji aturan siswa dan guru pada kelas Anggota. */
public class UjiAnggota {

    public static void main(String[] args) {
        Siswa siswa = new Siswa(0, "2024100001", "Andi", null, "X IPA 1");
        Guru guru = new Guru(0, "198501012010011001", "Budi", null);

        Uji.sama("jenis siswa", JenisAnggota.SISWA, siswa.getJenis());
        Uji.sama("batas pinjam siswa", 3, siswa.getBatasPinjam());
        Uji.sama("lama pinjam siswa", 7, siswa.getLamaPinjam());
        Uji.sama("denda siswa 2 hari", 1000, siswa.hitungDenda(2));
        Uji.sama("jenis guru", JenisAnggota.GURU, guru.getJenis());
        Uji.sama("batas pinjam guru", 5, guru.getBatasPinjam());
        Uji.sama("lama pinjam guru", 14, guru.getLamaPinjam());
        Uji.sama("denda guru 2 hari", 2000, guru.hitungDenda(2));
        Uji.sama("tidak terlambat tidak didenda", 0, siswa.hitungDenda(0));
        Uji.melempar("hari terlambat negatif ditolak", IllegalArgumentException.class, () -> siswa.hitungDenda(-1));

        List<Anggota> semua = List.of(siswa, guru);
        Uji.sama("polimorfisme denda siswa", 1500, semua.get(0).hitungDenda(3));
        Uji.sama("polimorfisme denda guru", 3000, semua.get(1).hitungDenda(3));

        Uji.sama("anggota baru aktif", StatusAnggota.AKTIF, siswa.getStatus());
        siswa.tangguhkan();
        Uji.sama("ditangguhkan", StatusAnggota.DITANGGUHKAN, siswa.getStatus());
        siswa.aktifkan();
        Uji.sama("aktif lagi", StatusAnggota.AKTIF, siswa.getStatus());
        guru.nonaktifkan();
        Uji.melempar("anggota nonaktif tidak bisa ditangguhkan", IllegalStateException.class, guru::tangguhkan);
        guru.setStatusDariDatabase(StatusAnggota.DITANGGUHKAN);
        Uji.sama("status dari database", StatusAnggota.DITANGGUHKAN, guru.getStatus());
        Uji.melempar("status null ditolak", NullPointerException.class, () -> guru.setStatusDariDatabase(null));
        Uji.selesai();
    }
}
