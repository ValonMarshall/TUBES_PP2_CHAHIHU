package perpustakaan.report;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import perpustakaan.view.ModelTabel;

/**
 * Pratinjau laporan sebelum dicetak. Tombol Cetak memakai {@link JTable#print}
 * dengan judul dan parameter di header, serta total dan nomor halaman di footer.
 */
public final class PratinjauLaporan extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Laporan laporan;
    private final JTable tabel;

    public PratinjauLaporan(Window induk, Laporan laporan) {
        super(induk, "Pratinjau - " + laporan.getJudul());
        this.laporan = laporan;
        tabel = new JTable(laporan.getModel());
        tabel.setAutoCreateRowSorter(true);
        tabel.setFillsViewportHeight(true);
        ModelTabel.rapikan(tabel);

        JLabel judul = new JLabel(laporan.getJudul());
        judul.setFont(judul.getFont().deriveFont(16f));
        JPanel atas = new JPanel(new GridLayout(2, 1));
        atas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        atas.add(judul);
        atas.add(new JLabel(laporan.getParameter()));

        JButton tombolCetak = new JButton("Cetak");
        JButton tombolTutup = new JButton("Tutup");
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(tombolCetak);
        tombol.add(tombolTutup);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        bawah.add(new JLabel(laporan.getModel().getRowCount() == 0 ? "Tidak ada data. " + laporan.getRingkasan()
                : laporan.getRingkasan()), BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolCetak.addActionListener(e -> cetak());
        tombolTutup.addActionListener(e -> dispose());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(induk);
    }

    public Laporan getLaporan() {
        return laporan;
    }

    private void cetak() {
        MessageFormat header = new MessageFormat(aman(laporan.getJudul() + " - " + laporan.getParameter()));
        MessageFormat footer = new MessageFormat(aman(laporan.getRingkasan()) + "    Halaman {0}");
        try {
            boolean selesai = tabel.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            if (!selesai) {
                JOptionPane.showMessageDialog(this, "Pencetakan dibatalkan.");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak: " + e.getMessage(), "Cetak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Tanda petik dan kurung kurawal punya arti khusus di MessageFormat, jadi diloloskan. */
    private static String aman(String teks) {
        return teks.replace("'", "''").replace("{", "'{'").replace("}", "'}'");
    }
}