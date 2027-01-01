package perpustakaan.view;

import static perpustakaan.view.ModelTabel.kolom;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import perpustakaan.model.DendaTertunggak;
import perpustakaan.model.Pengguna;
import perpustakaan.util.Format;

/**
 * Proses 4: daftar denda yang belum lunas dan pelunasannya. Buku yang lewat
 * jatuh tempo tetapi belum dikembalikan ikut tampil dengan denda berjalan.
 */
class PanelDenda extends JPanel {

    private static final long serialVersionUID = 1L;

    final JTextField isianCari = new JTextField(18);
    final JButton tombolCari = new JButton("Cari");
    final JButton tombolSemua = new JButton("Tampilkan Semua");
    final transient ModelTabel<DendaTertunggak> model = new ModelTabel<>(List.of(
            kolom("No Induk", String.class, DendaTertunggak::noInduk),
            kolom("Nama", String.class, DendaTertunggak::namaAnggota),
            kolom("Judul Buku", String.class, DendaTertunggak::judul),
            kolom("Durasi Keterlambatan", String.class, d -> d.hariTerlambat() == null ? "-"
                    : d.hariTerlambat() + " hari"),
            kolom("Jumlah (Rp)", Integer.class, DendaTertunggak::jumlah),
            kolom("Jenis Anggota", String.class, d -> d.jenisAnggota().name()),
            kolom("Jenis Denda", String.class, d -> d.jenis().name()),
            kolom("Status", String.class, d -> d.berjalan() ? "Berjalan, buku belum kembali" : "Belum lunas")));
    final JTable tabel = Ui.tabel(model);
    final JComboBox<String> filterJenis = Ui.filter(tabel, "Jenis Anggota", List.of("SISWA", "GURU"));
    final JButton tombolLunasi = new JButton("Lunasi Denda Terpilih");
    final JLabel pesan = Ui.labelPesan();
    transient Ui.Penanya penanya = Ui::tanya;

    private final transient Layanan layanan;
    private final transient Pengguna petugas;
    private transient List<String> kamus = List.of();

    PanelDenda(Layanan layanan, Pengguna petugas) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        this.petugas = petugas;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Cari nama / no induk:"));
        atas.add(isianCari);
        atas.add(tombolCari);
        atas.add(tombolSemua);
        atas.add(new JLabel("   Jenis anggota:"));
        atas.add(filterJenis);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolLunasi);
        bawah.add(new JLabel("Denda berjalan terus bertambah setiap hari dan bisa dilunasi setelah bukunya dikembalikan."));

        // No Induk dan Nama ditulis sekali untuk denda-denda milik anggota yang sama, seperti sel yang digabung.
        DefaultTableCellRenderer sekali = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                    int baris, int kolom) {
                boolean sama = baris > 0 && model.getBaris(t.convertRowIndexToModel(baris)).noInduk()
                        .equals(model.getBaris(t.convertRowIndexToModel(baris - 1)).noInduk());
                return super.getTableCellRendererComponent(t, sama ? "" : nilai, dipilih, fokus, baris, kolom);
            }
        };
        tabel.getColumnModel().getColumn(0).setCellRenderer(sekali);
        tabel.getColumnModel().getColumn(1).setCellRenderer(sekali);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolCari.addActionListener(e -> muat(""));
        isianCari.addActionListener(e -> muat(""));
        tombolSemua.addActionListener(e -> {
            isianCari.setText("");
            filterJenis.setSelectedItem(Ui.SEMUA);
            muat("");
        });
        Ui.saran(isianCari, () -> kamus, () -> muat(""));
        tombolLunasi.addActionListener(e -> lunasi());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muat("Daftar denda gagal dimuat: ");
            }
        });
        muat("");
    }

    private void muat(String awalanGagal) {
        String kataKunci = isianCari.getText();
        Pekerja.jalankan(pesan, awalanGagal, () -> layanan.denda().cariBelumLunas(kataKunci), hasil -> {
            model.setData(hasil);
            if (kataKunci.isBlank()) {
                List<String> semua = new ArrayList<>();
                hasil.forEach(d -> {
                    semua.add(d.namaAnggota());
                    semua.add(d.noInduk());
                });
                kamus = semua;
            }
            if (awalanGagal.isEmpty()) {
                if (hasil.isEmpty()) {
                    Ui.gagal(pesan, "Tidak ada denda yang belum lunas.");
                } else {
                    Ui.bersih(pesan);
                }
            }
        }, tombolCari);
    }

    private void lunasi() {
        DendaTertunggak d = Ui.terpilih(tabel, model);
        if (d == null) {
            Ui.gagal(pesan, "Pilih denda di tabel terlebih dahulu.");
            return;
        }
        if (d.berjalan()) {
            Ui.gagal(pesan, "Buku belum dikembalikan. Catat pengembaliannya dulu di menu Pengembalian.");
            return;
        }
        if (!penanya.tanya(this, "Terima pembayaran " + Format.rupiah(d.jumlah()) + " dari " + d.namaAnggota() + "?")) {
            return;
        }
        Pekerja.jalankan(pesan, () -> {
            layanan.denda().lunasi(petugas, d.idDenda());
            return d;
        }, x -> {
            Ui.berhasil(pesan, "Denda lunas: " + Format.rupiah(d.jumlah()) + " dari " + d.namaAnggota() + ".");
            muat("Pembayaran tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolLunasi);
    }
}
