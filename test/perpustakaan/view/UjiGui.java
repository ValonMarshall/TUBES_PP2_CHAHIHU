package perpustakaan.view;

import java.awt.Window;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import perpustakaan.DbUji;
import perpustakaan.Uji;
import perpustakaan.model.Anggota;
import perpustakaan.model.JenisAnggota;
import perpustakaan.report.LaporanBuku;
import perpustakaan.report.LaporanKeterlambatan;
import perpustakaan.util.Format;

/**
 * Uji GUI: mengisi field dan menekan tombol seperti pengguna (U01 sampai U03,
 * U18, U20, U21). Beberapa jendela akan muncul sebentar; jangan pakai mouse selama uji berjalan.
 */
public class UjiGui {

    public static void main(String[] args) throws Exception {
        DbUji.reset();
        LocalDate hariIni = LocalDate.now();
        LocalDate[] tanggal = {hariIni};
        Layanan layanan = Layanan.mysql(() -> tanggal[0]);
        FormLogin login = diEdt(() -> new FormLogin(layanan));

        edt(() -> isiLogin(login, "", ""));
        Uji.sama("U03 isian kosong ditolak di form", "Username wajib diisi.", teks(login.pesan));
        edt(() -> isiLogin(login, "admin", "salah"));
        tunggu("U02 kata sandi salah", () -> teks(login.pesan).equals("Username atau kata sandi salah."));

        edt(() -> isiLogin(login, "petugas1", "Petugas123!"));
        tunggu("login petugas", () -> login.menu != null);
        MenuUtama menuPetugas = login.menu;
        Uji.cek("U01 menu Buku (kelola) tidak tampil untuk petugas", !menuPetugas.tombolMenu.containsKey(MenuUtama.BUKU));
        Uji.cek("U01 menu Pengguna tidak tampil untuk petugas", !menuPetugas.tombolMenu.containsKey(MenuUtama.PENGGUNA));
        Uji.cek("petugas tetap bisa mencari buku", menuPetugas.tombolMenu.containsKey(MenuUtama.CARI_BUKU));
        edt(() -> menuPetugas.tombolKeluar.doClick());
        Uji.cek("keluar menutup menu", !menuPetugas.isDisplayable());
        Uji.sama("kata sandi dikosongkan setelah login", 0, login.isianSandi.getPassword().length);

        edt(() -> isiLogin(login, "admin", "Admin123!"));
        tunggu("login admin", () -> login.menu != null && login.menu != menuPetugas);
        MenuUtama menu = login.menu;
        Uji.cek("admin melihat menu Pengguna", menu.tombolMenu.containsKey(MenuUtama.PENGGUNA));
        Uji.cek("admin melihat menu Buku", menu.tombolMenu.containsKey(MenuUtama.BUKU));

        PanelAnggota pa = menu.panelAnggota;
        tunggu("daftar anggota termuat", () -> pa.model.getRowCount() == 6);
        Uji.cek("menu Anggota ditandai aktif", MenuUtama.ANGGOTA.equals(menu.menuAktif));
        Uji.cek("guru diberi tanda strip di kolom Kelas", pa.model.getData().stream()
                .anyMatch(a -> a.getJenis() == JenisAnggota.GURU) && "-".equals(nilaiKolom(pa, "198501012010011001", 3)));
        edt(() -> pa.filterJenis.setSelectedItem("GURU"));
        Uji.sama("filter jenis menampilkan guru saja", 2, pa.tabel.getRowCount());
        edt(() -> pa.tombolSemua.doClick());
        tunggu("Tampilkan Semua mengembalikan daftar", () -> pa.tabel.getRowCount() == 6);
        edt(() -> pa.pilihanJenis.setSelectedItem(JenisAnggota.GURU));
        Uji.cek("isian kelas disembunyikan untuk guru", !pa.isianKelas.isVisible());
        edt(() -> pa.pilihanJenis.setSelectedItem(JenisAnggota.SISWA));
        Uji.cek("isian kelas tampil untuk siswa", pa.isianKelas.isVisible());
        edt(() -> pa.aturKelas("XII IPS 3"));
        Uji.sama("kelas dari tiga pilihan", "XII IPS 3", pa.kelas());
        edt(() -> pa.tabel.setRowSelectionInterval(pa.tabel.convertRowIndexToView(baris(pa, "2023100003")),
                pa.tabel.convertRowIndexToView(baris(pa, "2023100003"))));
        Uji.cek("anggota ditangguhkan: tombol status mati", !pa.tombolStatus.isEnabled());
        edt(() -> pa.tabel.setRowSelectionInterval(pa.tabel.convertRowIndexToView(baris(pa, "2024100001")),
                pa.tabel.convertRowIndexToView(baris(pa, "2024100001"))));
        Uji.sama("anggota aktif: tombol Nonaktifkan", "Nonaktifkan", pa.tombolStatus.getText());
        edt(() -> {
            pa.tombolBaru.doClick();
            pa.isianNoInduk.setText("2025100010");
            pa.tombolSimpan.doClick();
        });
        Uji.sama("form menolak nama kosong", "Nama wajib diisi.", teks(pa.pesan));
        Uji.sama("isian lain tidak dihapus", "2025100010", pa.isianNoInduk.getText());
        edt(() -> {
            pa.pilihanJenis.setSelectedItem(JenisAnggota.SISWA);
            pa.isianNoInduk.setText("2025100009");
            pa.isianNama.setText("Fajar Nugraha");
            pa.isianEmail.setText("fajar@");
            pa.aturKelas("XI IPA 2");
            pa.tombolSimpan.doClick();
        });
        tunggu("U06 email salah ditolak", () -> teks(pa.pesan).equals("Format email salah, contoh: nama@sekolah.sch.id."));
        edt(() -> {
            pa.isianEmail.setText("fajar@contoh.sch.id");
            pa.tombolSimpan.doClick();
        });
        tunggu("U21 anggota tersimpan", () -> teks(pa.pesan).equals("Anggota tersimpan."));
        tunggu("daftar dimuat ulang", () -> pa.model.getRowCount() == 7);
        edt(() -> {
            pa.tabel.getRowSorter().toggleSortOrder(1);
            pa.tabel.getRowSorter().toggleSortOrder(1);
            pa.tabel.setRowSelectionInterval(0, 0);
        });
        Anggota teratas = pa.model.getBaris(pa.tabel.convertRowIndexToModel(0));
        Uji.sama("setelah diurutkan, form berisi anggota yang benar", teratas.getNama(), pa.isianNama.getText());

        PanelPeminjaman pp = menu.panelPeminjaman;
        edt(() -> {
            pp.isianNoInduk.setText("2025100009");
            pp.tombolCariAnggota.doClick();
        });
        tunggu("anggota ditemukan", () -> pp.anggota != null);
        edt(() -> {
            pp.isianKode.setText("B003-01");
            pp.tombolTambah.doClick();
        });
        tunggu("eksemplar dipinjam ditolak", () -> teks(pp.pesan).equals("Eksemplar B003-01 tidak tersedia (status DIPINJAM)."));
        edt(() -> {
            pp.isianKode.setText("B004-02");
            pp.tombolTambah.doClick();
        });
        tunggu("eksemplar masuk daftar", () -> pp.modelDipilih.getRowCount() == 1);
        edt(() -> pp.hapus(0));
        Uji.sama("tombol Hapus di baris menghapus buku dari daftar", 0, pp.modelDipilih.getRowCount());
        edt(() -> {
            pp.isianKode.setText("B004-02");
            pp.tombolTambah.doClick();
        });
        tunggu("eksemplar masuk daftar lagi", () -> pp.modelDipilih.getRowCount() == 1);
        edt(() -> pp.tombolSimpan.doClick());
        tunggu("U21 peminjaman tersimpan", () -> teks(pp.pesan).startsWith("Peminjaman tersimpan"));
        tunggu("pinjaman baru tampil di daftar semua pinjaman", () -> pp.modelAktif.getData().stream()
                .anyMatch(p -> p.namaAnggota().equals("Fajar Nugraha") && p.kodeEksemplar().equals("B004-02")));
        Uji.cek("daftar pinjaman berisi anggota lain juga", pp.modelAktif.getData().stream()
                .anyMatch(p -> !p.namaAnggota().equals("Fajar Nugraha")));
        Uji.cek("info anggota memakai kotak dengan ikon", pp.infoAnggota.getIcon() != null
                && pp.infoAnggota.getText().startsWith("Fajar Nugraha (SISWA, AKTIF) - meminjam 1 dari 3 buku"));
        Uji.sama("daftar pilihan dikosongkan", 0, pp.modelDipilih.getRowCount());

        tanggal[0] = hariIni.plusDays(8);
        PanelPengembalian pk = menu.panelPengembalian;
        pk.penanya = (induk, pesan) -> true;
        edt(() -> pk.tombolSemua.doClick());
        tunggu("pengembalian menampilkan semua pinjaman", () -> pk.model.getRowCount() > 1);
        edt(() -> {
            pk.isianNoInduk.setText("2025100009");
            pk.tombolCari.doClick();
        });
        tunggu("pinjaman tampil di pengembalian", () -> pk.model.getRowCount() == 1);
        edt(() -> {
            pk.tabel.setRowSelectionInterval(0, 0);
            pk.tombolKembali.doClick();
        });
        tunggu("U21 pengembalian terlambat tersimpan", () -> teks(pk.pesan).startsWith("Pengembalian tersimpan"));
        Uji.sama("pesan denda", "Pengembalian tersimpan. Total denda Rp500. Anggota ditangguhkan sampai denda lunas.",
                teks(pk.pesan));

        PanelDenda pd = menu.panelDenda;
        pd.penanya = (induk, pesan) -> true;
        edt(() -> {
            pd.isianCari.setText("Fajar");
            pd.tombolCari.doClick();
        });
        tunggu("denda Fajar tampil", () -> pd.model.getRowCount() == 1
                && pd.model.getBaris(0).namaAnggota().equals("Fajar Nugraha"));
        Uji.sama("durasi keterlambatan", "1 hari", pd.model.getValueAt(0, 3));
        perpustakaan.DbUji.ubah("INSERT INTO denda (id_pengembalian, jenis, jumlah) VALUES (1, 'HILANG', 5000)");
        edt(() -> pd.tombolSemua.doClick());
        tunggu("denda berjalan buku belum kembali tampil", () -> pd.model.getData().stream()
                .anyMatch(d -> d.berjalan() && d.noInduk().equals("2024100002")));
        String[] tampil = new String[pd.tabel.getRowCount() * 2];
        edt(() -> {
            for (int i = 0; i < pd.tabel.getRowCount(); i++) {
                for (int k = 0; k < 2; k++) {
                    tampil[i * 2 + k] = ((JLabel) pd.tabel.prepareRenderer(pd.tabel.getCellRenderer(i, k), i, k)).getText();
                }
            }
        });
        Uji.sama("dua denda Rizky: No Induk dan Nama hanya di baris pertama",
                java.util.List.of("2023100003", "Rizky Maulana", "", ""),
                java.util.Arrays.asList(tampil).subList(java.util.Arrays.asList(tampil).indexOf("2023100003"),
                        java.util.Arrays.asList(tampil).indexOf("2023100003") + 4));
        Uji.cek("baris anggota lain tetap menulis No Induk", java.util.Arrays.asList(tampil).contains("2024100002"));
        edt(() -> {
            for (int i = 0; i < pd.tabel.getRowCount(); i++) {
                if (pd.model.getBaris(pd.tabel.convertRowIndexToModel(i)).berjalan()) {
                    pd.tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
            pd.tombolLunasi.doClick();
        });
        Uji.sama("denda berjalan belum bisa dilunasi",
                "Buku belum dikembalikan. Catat pengembaliannya dulu di menu Pengembalian.", teks(pd.pesan));
        edt(() -> {
            pd.isianCari.setText("Fajar");
            pd.tombolCari.doClick();
        });
        tunggu("denda Fajar tampil lagi", () -> pd.model.getRowCount() == 1);
        edt(() -> {
            pd.tabel.setRowSelectionInterval(0, 0);
            pd.tombolLunasi.doClick();
        });
        tunggu("U21 denda lunas", () -> teks(pd.pesan).startsWith("Denda lunas"));
        Uji.sama("U21 anggota aktif lagi", "AKTIF", DbUji.nilai("SELECT status FROM anggota WHERE no_induk = '2025100009'"));

        tanggal[0] = hariIni;
        PanelLaporan pl = menu.panelLaporan;
        edt(() -> {
            pl.isianAwal.setText(Format.tanggal(hariIni));
            pl.isianAkhir.setText(Format.tanggal(hariIni));
            pl.tombolPratinjauPeminjaman.doClick();
        });
        tunggu("pratinjau laporan tampil", () -> pl.pratinjau != null);
        Uji.sama("U21 transaksi muncul di laporan", 1, pl.pratinjau.getLaporan().getModel().getRowCount());
        Uji.sama("laporan peminjaman memuat jenis", "SISWA", pl.pratinjau.getLaporan().getModel().getValueAt(0, 4));
        Uji.cek("laporan peminjaman memuat tanggal kembali",
                !"Belum dikembalikan".equals(pl.pratinjau.getLaporan().getModel().getValueAt(0, 6)));
        edt(() -> {
            pl.isianAwalBuku.setText(Format.tanggal(hariIni.minusDays(60)));
            pl.isianAkhirBuku.setText(Format.tanggal(hariIni));
            pl.tombolPratinjauBuku.doClick();
        });
        tunggu("pratinjau laporan buku", () -> pl.pratinjau.getLaporan() instanceof LaporanBuku);
        Uji.cek("ringkasan laporan buku", pl.pratinjau.getLaporan().getRingkasan().startsWith("Total peminjaman buku: "));
        edt(() -> {
            pl.isianAwal.setText(Format.tanggal(hariIni));
            pl.isianAkhir.setText(Format.tanggal(hariIni.minusDays(1)));
            pl.tombolPratinjauPeminjaman.doClick();
        });
        tunggu("U20 periode terbalik ditolak", () -> teks(pl.pesan).equals("Tanggal awal tidak boleh setelah tanggal akhir."));
        edt(() -> {
            pl.isianAwal.setText("31-02-2026");
            pl.tombolPratinjauPeminjaman.doClick();
        });
        Uji.sama("tanggal tidak ada ditolak", "Format Tanggal awal salah. Contoh: 05-01-2027.", teks(pl.pesan));
        edt(() -> menu.tombolMenu.get(MenuUtama.LAPORAN).doClick());
        tunggu("pilihan kelas termuat", () -> pl.pilihanKelas.getItemCount() == 4);
        edt(() -> pl.tombolPratinjauKeterlambatan.doClick());
        tunggu("pratinjau keterlambatan", () -> pl.pratinjau.getLaporan() instanceof LaporanKeterlambatan);
        Uji.cek("ringkasan keterlambatan", pl.pratinjau.getLaporan().getRingkasan().startsWith("Total buku terlambat: 4"));
        Uji.cek("laporan keterlambatan memuat kolom Jenis",
                pl.pratinjau.getLaporan().getModel().getColumnName(3).equals("Jenis"));

        PanelBuku pb = menu.panelBuku;
        edt(() -> {
            pb.isianCari.setText("tidak ada judul ini");
            pb.tombolCari.doClick();
        });
        tunggu("U18 pesan tidak ditemukan", () -> teks(pb.pesan).equals("Data tidak ditemukan."));
        Uji.sama("U18 tabel kosong", 0, pb.model.getRowCount());
        edt(() -> {
            pb.tombolBaru.doClick();
            pb.isianJudul.setText("Buku Uji");
            pb.isianPenulis.setText("Penulis");
            pb.isianPenerbit.setText("Penerbit");
            pb.isianTahun.setText("dua ribu");
            pb.tombolSimpan.doClick();
        });
        Uji.sama("tahun harus angka", "Tahun terbit harus berupa angka.", teks(pb.pesan));
        edt(() -> {
            pb.isianTahun.setText(String.valueOf(hariIni.getYear() + 1));
            pb.isianHarga.setText("50000");
            pb.tombolSimpan.doClick();
        });
        tunggu("U07 tahun depan ditolak", () -> teks(pb.pesan).startsWith("Tahun terbit harus antara 1900"));
        Uji.sama("harga diformat otomatis", "50.000", pb.isianHarga.getText());
        edt(() -> pb.isianIsbn.setText("9786020000066"));
        Uji.sama("ISBN diformat otomatis", "978-602-000-006-6", pb.isianIsbn.getText());
        edt(() -> pb.tombolSemua.doClick());
        tunggu("buku termuat lagi", () -> pb.model.getRowCount() > 0);
        edt(() -> pb.filterKategori.setSelectedItem("Fiksi"));
        Uji.cek("filter kategori", pb.tabel.getRowCount() > 0 && pb.tabel.getRowCount() < pb.model.getRowCount());

        PanelPengguna pu = menu.panelPengguna;
        tunggu("daftar akun termuat", () -> pu.model.getRowCount() == 3);
        boolean statusTeks = true;
        for (int i = 0; i < pu.model.getRowCount(); i++) {
            statusTeks &= java.util.Set.of("AKTIF", "NONAKTIF").contains(pu.model.getValueAt(i, 3));
        }
        Uji.cek("kolom status akun berupa teks AKTIF/NONAKTIF", statusTeks);

        for (Window w : Window.getWindows()) {
            edt(w::dispose);
        }
        Uji.selesai();
    }

    private static void isiLogin(FormLogin login, String username, String sandi) {
        login.isianUsername.setText(username);
        login.isianSandi.setText(sandi);
        login.tombolMasuk.doClick();
    }

    /** Indeks baris model untuk anggota dengan no induk itu. */
    private static int baris(PanelAnggota pa, String noInduk) {
        for (int i = 0; i < pa.model.getRowCount(); i++) {
            if (pa.model.getBaris(i).getNoInduk().equals(noInduk)) {
                return i;
            }
        }
        throw new IllegalStateException("Anggota " + noInduk + " tidak ada");
    }

    private static Object nilaiKolom(PanelAnggota pa, String noInduk, int kolom) {
        return pa.model.getValueAt(baris(pa, noInduk), kolom);
    }

    private static String teks(JLabel label) {
        return label.getText();
    }

    static void edt(Runnable aksi) throws Exception {
        SwingUtilities.invokeAndWait(aksi);
    }

    static <T> T diEdt(Callable<T> aksi) throws Exception {
        AtomicReference<T> hasil = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                hasil.set(aksi.call());
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
        return hasil.get();
    }

    /** Menunggu sampai kondisi terpenuhi (worker selesai), paling lama 15 detik. */
    static void tunggu(String nama, BooleanSupplier kondisi) throws Exception {
        long batas = System.currentTimeMillis() + 15_000;
        boolean[] ok = {false};
        while (System.currentTimeMillis() < batas) {
            SwingUtilities.invokeAndWait(() -> ok[0] = kondisi.getAsBoolean());
            if (ok[0]) {
                Uji.cek(nama, true);
                return;
            }
            Thread.sleep(50);
        }
        Uji.cek(nama + " (waktu habis)", false);
    }
}
