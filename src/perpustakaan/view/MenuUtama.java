package perpustakaan.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;

/** Menu utama. Isi berganti lewat CardLayout; menu admin tidak dibuat untuk petugas. */
public final class MenuUtama extends JFrame {

    private static final long serialVersionUID = 1L;

    static final String ANGGOTA = "anggota";
    static final String BUKU = "buku";
    static final String CARI_BUKU = "cari-buku";
    static final String PEMINJAMAN = "peminjaman";
    static final String PENGEMBALIAN = "pengembalian";
    static final String DENDA = "denda";
    static final String LAPORAN = "laporan";
    static final String PENGGUNA = "pengguna";

    final transient Map<String, JButton> tombolMenu = new LinkedHashMap<>();
    final JButton tombolKeluar = new JButton(Ui.ikonKeluar());
    final PanelAnggota panelAnggota;
    final PanelBuku panelBuku;
    final PanelPeminjaman panelPeminjaman;
    final PanelPengembalian panelPengembalian;
    final PanelDenda panelDenda;
    final PanelLaporan panelLaporan;
    final PanelPengguna panelPengguna;

    private static final Color AKTIF = new Color(44, 94, 160);

    /** Nama menu yang sedang tampil. */
    String menuAktif;
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JPanel daftarMenu = new JPanel(new GridLayout(0, 1, 4, 4));

    public MenuUtama(Layanan layanan, Pengguna pengguna, FormLogin login) {
        super("Perpustakaan Sekolah");
        boolean admin = pengguna.getPeran() == Peran.ADMIN;
        panelAnggota = new PanelAnggota(layanan);
        panelBuku = new PanelBuku(layanan, admin);
        panelPeminjaman = new PanelPeminjaman(layanan, pengguna);
        panelPengembalian = new PanelPengembalian(layanan, pengguna);
        panelDenda = new PanelDenda(layanan, pengguna);
        panelLaporan = new PanelLaporan(layanan);
        panelPengguna = admin ? new PanelPengguna(layanan, pengguna) : null;

        tambah(ANGGOTA, "Anggota", panelAnggota);
        tambah(admin ? BUKU : CARI_BUKU, admin ? "Buku" : "Cari Buku", panelBuku);
        tambah(PEMINJAMAN, "Peminjaman", panelPeminjaman);
        tambah(PENGEMBALIAN, "Pengembalian", panelPengembalian);
        tambah(DENDA, "Denda", panelDenda);
        tambah(LAPORAN, "Laporan", panelLaporan);
        if (admin) {
            tambah(PENGGUNA, "Pengguna", panelPengguna);
        }

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JLabel namaPengguna = new JLabel(pengguna.getNama() + " (" + pengguna.getPeran() + ")");
        namaPengguna.setFont(namaPengguna.getFont().deriveFont(Font.BOLD));
        atas.add(namaPengguna, BorderLayout.CENTER);
        tombolKeluar.setToolTipText("Keluar");
        // Hanya kotak merah dari ikon yang terlihat, tanpa bingkai tombol bawaan.
        tombolKeluar.setBorderPainted(false);
        tombolKeluar.setContentAreaFilled(false);
        tombolKeluar.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tombolKeluar.setRolloverEnabled(true);
        tombolKeluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        tombolKeluar.getAccessibleContext().setAccessibleName("Keluar");
        atas.add(tombolKeluar, BorderLayout.EAST);
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        kiri.add(daftarMenu, BorderLayout.NORTH);

        setLayout(new BorderLayout());
        add(atas, BorderLayout.NORTH);
        add(kiri, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        tombolKeluar.addActionListener(e -> {
            dispose();
            login.tampilkanLagi();
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        aktifkan(ANGGOTA);
        setSize(1180, 700);
        setLocationRelativeTo(null);
    }

    private void tambah(String nama, String teks, JComponent panel) {
        JButton tombol = new JButton(teks);
        tombol.addActionListener(e -> aktifkan(nama));
        tombolMenu.put(nama, tombol);
        daftarMenu.add(tombol);
        isi.add(panel, nama);
    }

    /** Menampilkan isi menu dan menandai tombolnya: biru tebal untuk menu aktif, biasa untuk lainnya. */
    void aktifkan(String nama) {
        kartu.show(isi, nama);
        tombolMenu.forEach((n, t) -> {
            boolean aktif = n.equals(nama);
            t.setBackground(aktif ? AKTIF : UIManager.getColor("Button.background"));
            t.setForeground(aktif ? Color.WHITE : UIManager.getColor("Button.foreground"));
            t.setFont(t.getFont().deriveFont(aktif ? Font.BOLD : Font.PLAIN));
        });
        menuAktif = nama;
    }
}
