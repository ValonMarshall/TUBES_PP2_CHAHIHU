package perpustakaan.report;


import static perpustakaan.service.UjiLogin.ditolak;


import java.time.LocalDate;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.dao.AnggotaDaoMysql;
import perpustakaan.dao.PeminjamanDaoMysql;
import perpustakaan.dao.PengembalianDaoMysql;
import perpustakaan.util.Format;

/** Uji laporan peminjaman per periode (U19, U20) dan laporan keterlambatan per kelas. */
public class UjiLaporan {


    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.now();
        LaporanService layanan = new LaporanService(new PeminjamanDaoMysql(), new PengembalianDaoMysql(),
                new AnggotaDaoMysql(), () -> hariIni);


        LaporanPeminjaman baru = layanan.peminjaman(hariIni.minusDays(12), hariIni);
        Uji.sama("U19 periode pertama: 2 transaksi", 2, baru.getTotalTransaksi());
        Uji.sama("U19 periode pertama: 2 buku", 2, baru.getTotalBuku());
        LaporanPeminjaman lama = layanan.peminjaman(hariIni.minusDays(30), hariIni.minusDays(20));
        Uji.sama("U19 periode kedua: 3 transaksi", 3, lama.getTotalTransaksi());
        Uji.sama("U19 baris tabel sama dengan transaksi", 3, lama.getModel().getRowCount());
        Uji.sama("tanggal batas ikut dihitung", 1, layanan.peminjaman(hariIni.minusDays(2), hariIni.minusDays(2))
                .getTotalTransaksi());
        Uji.sama("periode kosong", 0, layanan.peminjaman(hariIni.plusDays(1), hariIni.plusDays(9)).getTotalTransaksi());
        Uji.sama("ringkasan peminjaman", "Total transaksi: 2    Total buku: 2", baru.getRingkasan());
        Uji.sama("jenis anggota guru di laporan", "GURU", nilai(lama, 4, 4));
        Uji.sama("tanggal kembali transaksi yang belum kembali", "Belum dikembalikan", nilai(baru, 2, 6));
        Uji.sama("tanggal kembali transaksi yang sudah kembali",
                Format.tanggal(((java.sql.Date) DbUji.nilai("SELECT k.tanggal_kembali FROM pengembalian k "
                        + "JOIN detail_peminjaman d ON d.id_detail = k.id_detail WHERE d.id_peminjaman = 4")).toLocalDate()),
                nilai(lama, 4, 6));


        LaporanBuku buku = layanan.buku(hariIni.minusDays(60), hariIni);
        Uji.sama("laporan buku: total sama dengan jumlah buku dipinjam",
                ((Number) DbUji.nilai("SELECT COUNT(*) FROM detail_peminjaman")).intValue(), buku.getTotalPeminjaman());
        Uji.sama("laporan buku: total per kategori sama dengan total", buku.getTotalPeminjaman(),
                buku.getPerKategori().values().stream().mapToInt(Integer::intValue).sum());
        int sebelumnya = Integer.MAX_VALUE;
        boolean urut = true;
        for (int jumlah : buku.getPerKategori().values()) {
            urut &= jumlah <= sebelumnya;
            sebelumnya = jumlah;
        }
        Uji.cek("kategori diurutkan dari yang paling sering", urut);
        Uji.cek("ringkasan laporan buku", buku.getRingkasan().startsWith("Total peminjaman buku: "
                + buku.getTotalPeminjaman() + "    Per kategori: "));
        Uji.sama("laporan buku periode kosong", 0, layanan.buku(hariIni.plusDays(1), hariIni.plusDays(9))
                .getTotalPeminjaman());
        ditolak("laporan buku periode terbalik", "Tanggal awal tidak boleh setelah tanggal akhir.",
                () -> layanan.buku(hariIni, hariIni.minusDays(1)));
        Uji.sama("keterangan periode", "Periode " + Format.tanggal(hariIni.minusDays(12)) + " s.d. "
                + Format.tanggal(hariIni), baru.getParameter());
        ditolak("U20 tanggal awal setelah tanggal akhir", "Tanggal awal tidak boleh setelah tanggal akhir.",
                () -> layanan.peminjaman(hariIni, hariIni.minusDays(1)));
        ditolak("tanggal kosong", "Tanggal awal dan tanggal akhir wajib diisi.", () -> layanan.peminjaman(null, hariIni));


        LaporanKeterlambatan semua = layanan.keterlambatan(null);
        Uji.sama("terlambat semua anggota, termasuk guru", 3, semua.getTotalBuku());
        Uji.sama("denda: 2000 tercatat + 1500 perkiraan", 3500, semua.getTotalDenda());
        Uji.sama("ringkasan keterlambatan", "Total buku terlambat: 3    Total denda keterlambatan: Rp3.500",
                semua.getRingkasan());
        boolean adaGuru = false;
        for (int i = 0; i < semua.getModel().getRowCount(); i++) {
            adaGuru |= "GURU".equals(semua.getModel().getValueAt(i, 3)) && "-".equals(semua.getModel().getValueAt(i, 0));
        }
        Uji.cek("guru tampil dengan jenis GURU dan kelas -", adaGuru);
        LaporanKeterlambatan xipa1 = layanan.keterlambatan("X IPA 1");
        Uji.sama("terlambat kelas X IPA 1", 1, xipa1.getTotalBuku());
        Uji.sama("keterangan kelas", "Siswa kelas X IPA 1", xipa1.getParameter());
        Uji.sama("keterangan semua anggota", "Semua anggota (siswa dan guru)", semua.getParameter());
        Uji.sama("kolom tanggal bertipe LocalDate", LocalDate.class, semua.getModel().getColumnClass(5));
        Uji.sama("format rupiah", "Rp1.250.000", Format.rupiah(1250000));
        Uji.sama("daftar kelas untuk pilihan", 2, layanan.daftarKelas().size());
        Uji.selesai();
    }

     /** Nilai satu kolom pada baris transaksi {@code idPeminjaman}. */
    private static Object nilai(LaporanPeminjaman laporan, int idPeminjaman, int kolom) {
        for (int i = 0; i < laporan.getModel().getRowCount(); i++) {
            if (laporan.getModel().getBaris(i).idPeminjaman() == idPeminjaman) {
                return laporan.getModel().getValueAt(i, kolom);
            }
        }
        throw new IllegalStateException("Transaksi " + idPeminjaman + " tidak ada di laporan");
    }
}
