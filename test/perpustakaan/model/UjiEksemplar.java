package perpustakaan.model;

import java.time.LocalDate;
import java.util.List;
import perpustakaan.Uji;

/** Uji perubahan status eksemplar dan aturan dasar transaksi. */
public class UjiEksemplar {

    public static void main(String[] args) {
        Eksemplar e = new Eksemplar(1, 1, "B001-01", "R-A1", StatusEksemplar.TERSEDIA);
        e.pinjam();
        Uji.sama("dipinjam", StatusEksemplar.DIPINJAM, e.getStatus());
        e.kembalikan();
        Uji.sama("tersedia lagi", StatusEksemplar.TERSEDIA, e.getStatus());
        e.pinjam();
        e.tandaiHilang();
        Uji.sama("hilang", StatusEksemplar.HILANG, e.getStatus());

        Eksemplar dipinjam = new Eksemplar(2, 1, "B001-02", "R-A1", StatusEksemplar.DIPINJAM);
        Uji.melempar("eksemplar dipinjam tidak bisa dipinjam lagi", IllegalStateException.class, dipinjam::pinjam);
        Uji.melempar("eksemplar dipinjam tidak bisa ditandai rusak", IllegalStateException.class, dipinjam::tandaiRusak);
        Eksemplar tersedia = new Eksemplar(3, 1, "B001-03", "R-A1", StatusEksemplar.TERSEDIA);
        Uji.melempar("eksemplar tersedia tidak bisa dikembalikan", IllegalStateException.class, tersedia::kembalikan);
        Uji.melempar("eksemplar tersedia tidak bisa hilang saat dipinjam", IllegalStateException.class,
                tersedia::tandaiHilang);
        tersedia.tandaiRusak();
        Uji.sama("rusak", StatusEksemplar.RUSAK, tersedia.getStatus());
        Uji.melempar("eksemplar rusak tidak bisa dipinjam", IllegalStateException.class, tersedia::pinjam);
        tersedia.perbaiki();
        Uji.sama("rusak diperbaiki menjadi tersedia", StatusEksemplar.TERSEDIA, tersedia.getStatus());
        Uji.melempar("eksemplar tersedia tidak bisa diperbaiki", IllegalStateException.class, tersedia::perbaiki);

        LocalDate hariIni = LocalDate.of(2026, 12, 15);
        Peminjaman p = new Peminjaman(0, 1, 2, hariIni, hariIni.plusDays(7), List.of(new DetailPeminjaman(0, 0, 5)));
        Uji.sama("detail peminjaman tersimpan", 1, p.getDetail().size());
        Uji.melempar("jatuh tempo sebelum tanggal pinjam ditolak", IllegalArgumentException.class,
                () -> new Peminjaman(0, 1, 2, hariIni, hariIni.minusDays(1), List.of()));
        Uji.melempar("denda 0 ditolak", IllegalArgumentException.class,
                () -> new Denda(0, 1, JenisDenda.TERLAMBAT, 0, null, null));
        Uji.sama("denda belum lunas", false, new Denda(0, 1, JenisDenda.HILANG, 75000, null, null).isLunas());
        Uji.sama("kategori buku", List.of("Pelajaran", "Fiksi", "Nonfiksi", "Referensi"), Buku.KATEGORI);
        Uji.selesai();
    }
}
