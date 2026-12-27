package perpustakaan.view;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import perpustakaan.report.Laporan;
import perpustakaan.report.PratinjauLaporan;
import perpustakaan.util.Format;


/** F6: tiga laporan dengan pratinjau dan cetak. */
class PanelLaporan extends JPanel {


    private static final long serialVersionUID = 1L;


    private static final String SEMUA_KELAS = "Semua (siswa dan guru)";


    final JTextField isianAwal = new JTextField(10);
    final JTextField isianAkhir = new JTextField(10);
    final JButton tombolPratinjauPeminjaman = new JButton("Pratinjau");
    final JTextField isianAwalBuku = new JTextField(10);
    final JTextField isianAkhirBuku = new JTextField(10);
    final JButton tombolPratinjauBuku = new JButton("Pratinjau");
    final JComboBox<String> pilihanKelas = new JComboBox<>(new String[] {SEMUA_KELAS});
    final JButton tombolPratinjauKeterlambatan = new JButton("Pratinjau");
    final JLabel pesan = Ui.labelPesan();
    transient PratinjauLaporan pratinjau;


    private final transient Layanan layanan;


    PanelLaporan(Layanan layanan) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        LocalDate hariIni = LocalDate.now();
        isianAwal.setText(Format.tanggal(hariIni.withDayOfMonth(1)));
        isianAkhir.setText(Format.tanggal(hariIni));
        isianAwalBuku.setText(Format.tanggal(hariIni.withDayOfYear(1)));
        isianAkhirBuku.setText(Format.tanggal(hariIni));


        JPanel peminjaman = new JPanel(new FlowLayout(FlowLayout.LEFT));
        peminjaman.setBorder(BorderFactory.createTitledBorder("Laporan peminjaman per periode"));
        peminjaman.add(new JLabel("Tanggal awal (dd-MM-yyyy):"));
        peminjaman.add(isianAwal);
        peminjaman.add(new JLabel("Tanggal akhir:"));
        peminjaman.add(isianAkhir);
        peminjaman.add(tombolPratinjauPeminjaman);
        JPanel buku = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buku.setBorder(BorderFactory.createTitledBorder("Laporan buku yang dipinjam dan kategori terbanyak"));
        buku.add(new JLabel("Tanggal awal (dd-MM-yyyy):"));
        buku.add(isianAwalBuku);
        buku.add(new JLabel("Tanggal akhir:"));
        buku.add(isianAkhirBuku);
        buku.add(tombolPratinjauBuku);
        JPanel keterlambatan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        keterlambatan.setBorder(BorderFactory.createTitledBorder("Laporan keterlambatan anggota"));
        keterlambatan.add(new JLabel("Anggota / kelas:"));
        keterlambatan.add(pilihanKelas);
        keterlambatan.add(tombolPratinjauKeterlambatan);
        JPanel isi = new JPanel(new GridLayout(3, 1, 8, 8));
        isi.add(peminjaman);
        isi.add(buku);
        isi.add(keterlambatan);


        add(isi, BorderLayout.NORTH);
        tombolPratinjauPeminjaman.addActionListener(e -> laporanPeminjaman());
        tombolPratinjauBuku.addActionListener(e -> laporanBuku());
        tombolPratinjauKeterlambatan.addActionListener(e -> laporanKeterlambatan());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatKelas();
            }
        });
    }


    /** Daftar kelas dimuat ulang setiap kali menu Laporan dibuka, agar kelas baru ikut tampil. */
    private void muatKelas() {
        Object pilihanLama = pilihanKelas.getSelectedItem();
        Pekerja.jalankan(pesan, "Daftar kelas gagal dimuat: ", () -> layanan.laporan().daftarKelas(), kelas -> {
            pilihanKelas.removeAllItems();
            pilihanKelas.addItem(SEMUA_KELAS);
            for (String k : kelas) {
                pilihanKelas.addItem(k);
            }
            pilihanKelas.setSelectedItem(pilihanLama);
        }, tombolPratinjauKeterlambatan);
    }


    private void laporanPeminjaman() {
        LocalDate awal;
        LocalDate akhir;
        try {
            awal = Ui.tanggal(isianAwal, "Tanggal awal");
            akhir = Ui.tanggal(isianAkhir, "Tanggal akhir");
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        Pekerja.jalankan(pesan, () -> layanan.laporan().peminjaman(awal, akhir), this::tampilkan,
                tombolPratinjauPeminjaman);
    }


    private void laporanBuku() {
        LocalDate awal;
        LocalDate akhir;
        try {
            awal = Ui.tanggal(isianAwalBuku, "Tanggal awal");
            akhir = Ui.tanggal(isianAkhirBuku, "Tanggal akhir");
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        Pekerja.jalankan(pesan, () -> layanan.laporan().buku(awal, akhir), this::tampilkan, tombolPratinjauBuku);
    }


    private void laporanKeterlambatan() {
        String pilihan = (String) pilihanKelas.getSelectedItem();
        String kelas = SEMUA_KELAS.equals(pilihan) ? null : pilihan;
        Pekerja.jalankan(pesan, () -> layanan.laporan().keterlambatan(kelas), this::tampilkan,
                tombolPratinjauKeterlambatan);
    }


    private void tampilkan(Laporan laporan) {
        Ui.bersih(pesan);
        if (pratinjau != null) {
            pratinjau.dispose();
        }
        pratinjau = new PratinjauLaporan(SwingUtilities.getWindowAncestor(this), laporan);
        pratinjau.setVisible(true);
    }
}
