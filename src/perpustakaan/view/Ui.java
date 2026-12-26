package perpustakaan.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Popup;
import javax.swing.PopupFactory;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Pembantu tampilan yang dipakai semua form. */
final class Ui {

    private static final DateTimeFormatter TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Color MERAH = new Color(180, 0, 0);
    private static final Color HIJAU = new Color(0, 120, 0);
    /** Client property label pesan: komponen yang menunjukkan jendela tempat popup pesan muncul. */
    static final String JANGKAR = "jangkarPesan";
    /** Pilihan filter yang berarti tidak menyaring. */
    static final String SEMUA = "Semua";

    private static Popup popupAktif;
    private static Timer penutupPopup;

    /** Pertanyaan ya/tidak. Bisa diganti saat uji agar tidak menunggu klik. */
    @FunctionalInterface
    interface Penanya {
        boolean tanya(Component induk, String pesan);
    }

    private Ui() {
    }

    static boolean tanya(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /**
     * Label penyimpan pesan terakhir. Label ini tidak dipasang di layar; pesan
     * tampil sebagai popup di tengah atas jendela.
     */
    static JLabel labelPesan() {
        return new JLabel(" ");
    }

    static void berhasil(JLabel label, String pesan) {
        tampilkan(label, pesan, HIJAU, new Color(232, 245, 233));
    }

    static void gagal(JLabel label, String pesan) {
        tampilkan(label, pesan, MERAH, new Color(253, 236, 236));
    }

    static void bersih(JLabel label) {
        label.setText(" ");
        tutupPopup();
    }

    /** Menampilkan pesan isian yang salah, lalu memindahkan fokus ke field itu. */
    static void gagal(JLabel label, IsianSalah e) {
        label.putClientProperty(JANGKAR, e.getKomponen());
        try {
            gagal(label, e.getMessage());
        } finally {
            label.putClientProperty(JANGKAR, null);
        }
        e.getKomponen().requestFocusInWindow();
    }

    private static void tampilkan(JLabel label, String pesan, Color warna, Color latar) {
        label.setForeground(warna);
        label.setText(pesan);
        tutupPopup();
        Component jangkar = jangkar(label);
        if (jangkar == null || !jangkar.isShowing()) {
            return;
        }
        JLabel isi = new JLabel(pesan);
        isi.setOpaque(true);
        isi.setBackground(latar);
        isi.setForeground(warna);
        isi.setFont(isi.getFont().deriveFont(java.awt.Font.BOLD, isi.getFont().getSize2D() + 1f));
        isi.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(warna, 2),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        // Selalu di tengah atas jendela agar letaknya sama di semua menu dan mudah terlihat.
        Component wadah = javax.swing.SwingUtilities.getRootPane(jangkar).getContentPane();
        Point titik = wadah.getLocationOnScreen();
        Popup popup = PopupFactory.getSharedInstance().getPopup(wadah, isi,
                titik.x + (wadah.getWidth() - isi.getPreferredSize().width) / 2, titik.y + 8);
        popup.show();
        popupAktif = popup;
        isi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tutupPopup();
            }
        });
        penutupPopup = new Timer(5000, e -> tutupPopup());
        penutupPopup.setRepeats(false);
        penutupPopup.start();
    }

    /** Komponen yang ditunjuk pemanggil, atau komponen yang sedang fokus (biasanya tombol yang baru diklik). */
    private static Component jangkar(JLabel label) {
        if (label.getClientProperty(JANGKAR) instanceof Component c && c.isShowing()) {
            return c;
        }
        return KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
    }

    private static void tutupPopup() {
        if (penutupPopup != null) {
            penutupPopup.stop();
            penutupPopup = null;
        }
        if (popupAktif != null) {
            popupAktif.hide();
            popupAktif = null;
        }
    }

    /**
     * Panel dua kolom: label di kiri, komponen di kanan. Baris yang komponennya
     * disembunyikan dengan {@link #tampilkanBaris} tidak memakan tempat.
     */
    static JPanel form(Object... labelDanKomponen) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);
        g.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labelDanKomponen.length; i += 2) {
            Component komponen = (Component) labelDanKomponen[i + 1];
            JLabel label = new JLabel(labelDanKomponen[i].toString());
            label.setLabelFor(komponen);
            g.gridy = i / 2;
            g.gridx = 0;
            g.weightx = 0;
            panel.add(label, g);
            g.gridx = 1;
            g.weightx = 1;
            panel.add(komponen, g);
        }
        return panel;
    }

    /** Menampilkan atau menyembunyikan satu baris form beserta labelnya. */
    static void tampilkanBaris(JComponent komponen, boolean tampil) {
        komponen.setVisible(tampil);
        if (komponen.getParent() != null) {
            for (Component c : komponen.getParent().getComponents()) {
                if (c instanceof JLabel l && l.getLabelFor() == komponen) {
                    l.setVisible(tampil);
                }
            }
            komponen.getParent().revalidate();
        }
    }

    static JTable tabel(TableModel model) {
        JTable tabel = new JTable(model);
        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ModelTabel.rapikan(tabel);
        tabel.setFillsViewportHeight(true);
        return tabel;
    }

    /**
     * Isi kolom {@code kolomModel} digambar sebagai tombol. Klik pada sel itu
     * ditangani pemilik tabel lewat MouseListener.
     */
    static void tombolDiTabel(JTable tabel, int kolomModel) {
        JButton tombol = new JButton();
        tabel.getColumnModel().getColumn(tabel.convertColumnIndexToView(kolomModel))
                .setCellRenderer((t, nilai, dipilih, fokus, baris, kolom) -> {
                    tombol.setText(String.valueOf(nilai));
                    return tombol;
                });
        tabel.getColumnModel().getColumn(tabel.convertColumnIndexToView(kolomModel)).setMaxWidth(90);
    }

    /** Baris yang dipilih, dibaca dari model setelah indeks diubah. Null jika tidak ada. */
    static <T> T terpilih(JTable tabel, ModelTabel<T> model) {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : model.getBaris(tabel.convertRowIndexToModel(baris));
    }

    /**
     * Pilihan filter untuk satu kolom tabel. Pilihan pertama "Semua"; pilihan
     * lain menampilkan baris yang isi kolomnya sama persis. Pengurutan lewat
     * judul kolom tetap berjalan.
     */
    static JComboBox<String> filter(JTable tabel, String namaKolom, List<String> pilihan) {
        JComboBox<String> kotak = new JComboBox<>();
        kotak.addItem(SEMUA);
        pilihan.forEach(kotak::addItem);
        int kolom = tabel.getModel().getColumnCount() - 1;
        while (kolom >= 0 && !tabel.getModel().getColumnName(kolom).equals(namaKolom)) {
            kolom--;
        }
        if (kolom < 0) {
            throw new IllegalArgumentException("Kolom " + namaKolom + " tidak ada");
        }
        int indeks = kolom;
        kotak.addActionListener(e -> {
            @SuppressWarnings("unchecked")
            TableRowSorter<TableModel> sorter = (TableRowSorter<TableModel>) tabel.getRowSorter();
            Object dipilih = kotak.getSelectedItem();
            sorter.setRowFilter(dipilih == null || SEMUA.equals(dipilih) ? null
                    : RowFilter.regexFilter("^" + Pattern.quote(dipilih.toString()) + "$", indeks));
        });
        return kotak;
    }

    /**
     * Saran saat mengetik di kolom pencarian. Contoh: ketik "r", muncul semua
     * isian yang diawali huruf r atau punya kata yang diawali r. Klik saran atau
     * pilih dengan panah lalu Enter untuk mencarinya.
     */
    static void saran(JTextField field, Supplier<List<String>> sumber, Runnable cari) {
        DefaultListModel<String> isi = new DefaultListModel<>();
        JList<String> daftar = new JList<>(isi);
        daftar.setFocusable(false);
        JPopupMenu menu = new JPopupMenu();
        menu.setFocusable(false);
        menu.add(new JScrollPane(daftar));
        Runnable perbarui = () -> {
            String teks = field.getText().trim().toLowerCase(Locale.ROOT);
            List<String> cocok = teks.isEmpty() || !field.hasFocus() ? List.of() : sumber.get().stream()
                    .filter(s -> s != null && cocok(s.toLowerCase(Locale.ROOT), teks)).distinct().sorted()
                    .limit(8).toList();
            if (cocok.isEmpty() || cocok.size() == 1 && cocok.get(0).equalsIgnoreCase(teks)) {
                menu.setVisible(false);
                return;
            }
            isi.clear();
            isi.addAll(cocok);
            daftar.setVisibleRowCount(cocok.size());
            menu.setPopupSize(Math.max(field.getWidth(), daftar.getPreferredSize().width + 24),
                    daftar.getPreferredScrollableViewportSize().height + 8);
            if (!menu.isVisible()) {
                menu.show(field, 0, field.getHeight());
            }
            field.requestFocusInWindow();
        };
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                SwingUtilities.invokeLater(perbarui);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                SwingUtilities.invokeLater(perbarui);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                // Perubahan atribut teks tidak mengubah saran.
            }
        });
        daftar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String dipilih = daftar.getSelectedValue();
                if (dipilih != null) {
                    menu.setVisible(false);
                    field.setText(dipilih);
                    menu.setVisible(false);
                    cari.run();
                }
            }
        });
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!menu.isVisible()) {
                    return;
                }
                int i = daftar.getSelectedIndex();
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_DOWN -> daftar.setSelectedIndex(Math.min(i + 1, isi.size() - 1));
                    case KeyEvent.VK_UP -> daftar.setSelectedIndex(Math.max(i - 1, 0));
                    case KeyEvent.VK_ESCAPE -> menu.setVisible(false);
                    case KeyEvent.VK_ENTER -> {
                        // Enter tetap diteruskan ke ActionListener field, jadi pencarian langsung jalan.
                        if (i >= 0) {
                            field.setText(daftar.getSelectedValue());
                        }
                        menu.setVisible(false);
                    }
                    default -> {
                        return;
                    }
                }
                daftar.ensureIndexIsVisible(daftar.getSelectedIndex());
            }
        });
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                menu.setVisible(false);
            }
        });
    }

    private static boolean cocok(String isian, String teks) {
        return isian.startsWith(teks) || isian.contains(" " + teks);
    }

    /**
     * Isian angka yang langsung diformat saat diketik, misalnya harga
     * ({@code Format::ribuan}) atau ISBN ({@code Format::isbn}). Selain angka diabaikan.
     */
    static void formatOtomatis(JTextField field, int digitMaks, Function<String, String> format) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String teks, AttributeSet atribut)
                    throws BadLocationException {
                replace(fb, offset, 0, teks, atribut);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int panjang) throws BadLocationException {
                replace(fb, offset, panjang, "", null);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int panjang, String teks, AttributeSet atribut)
                    throws BadLocationException {
                String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
                String baru = lama.substring(0, offset) + (teks == null ? "" : teks) + lama.substring(offset + panjang);
                String angka = baru.replaceAll("\\D", "");
                if (angka.length() > digitMaks) {
                    angka = angka.substring(0, digitMaks);
                }
                fb.replace(0, lama.length(), format.apply(angka), atribut);
            }
        });
    }

    /** Kotak keterangan anggota dengan ikon orang. Bentuknya kotak teks, bukan tombol. */
    static JLabel kotakInfo(String teksAwal) {
        JLabel label = new JLabel(teksAwal, ikonOrang(), JLabel.LEFT);
        label.setIconTextGap(8);
        label.setOpaque(true);
        label.setBackground(new Color(247, 249, 252));
        label.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(190, 198, 210)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return label;
    }

    /**
     * Ikon tombol keluar: kotak merah berisi pintu putih, panah ke luar, dan tulisan LOG OUT.
     * Warnanya lebih terang saat kursor di atas tombol dan lebih gelap saat ditekan.
     */
    static Icon ikonKeluar() {
        return new Icon() {
            private static final float SKALA = 0.8f;

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                // Digambar pada ukuran 70x56 lalu diperkecil menjadi 80%.
                g2.translate(x, y);
                g2.scale(SKALA, SKALA);
                x = 0;
                y = 0;
                javax.swing.ButtonModel m = c instanceof JButton b ? b.getModel() : null;
                Color merah = m != null && m.isPressed() ? new Color(165, 25, 25)
                        : m != null && m.isRollover() ? new Color(225, 55, 50) : new Color(204, 36, 36);
                g2.setPaint(new java.awt.GradientPaint(x, y, merah.brighter(), x, y + 56, merah));
                g2.fillRoundRect(x, y, 70, 56, 8, 8);
                g2.setColor(new Color(140, 20, 20));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x + 1, y + 1, 68, 54, 8, 8);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawPolyline(new int[] {x + 34, x + 34, x + 48, x + 48, x + 34, x + 34},
                        new int[] {y + 13, y + 6, y + 6, y + 34, y + 34, y + 27}, 6);
                g2.fillRect(x + 29, y + 17, 12, 6);
                g2.fillPolygon(new int[] {x + 20, x + 30, x + 30}, new int[] {y + 20, y + 13, y + 27}, 3);

                g2.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, 12));
                java.awt.FontMetrics fm = g2.getFontMetrics();
                g2.drawString("LOG OUT", x + (70 - fm.stringWidth("LOG OUT")) / 2, y + 50);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return Math.round(70 * SKALA);
            }

            @Override
            public int getIconHeight() {
                return Math.round(56 * SKALA);
            }
        };
    }

    /** Ikon orang sederhana: kepala bulat dan badan setengah lingkaran. */
    static Icon ikonOrang() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(70, 95, 130));
                g2.setStroke(new BasicStroke(1f));
                g2.fillOval(x + 6, y + 1, 8, 8);
                g2.fillArc(x + 2, y + 10, 16, 16, 0, 180);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 20;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }

    static String wajib(JTextField field, String nama) throws IsianSalah {
        String isi = field.getText().trim();
        if (isi.isEmpty()) {
            throw new IsianSalah(field, nama + " wajib diisi.");
        }
        return isi;
    }

    /** Angka bulat. Titik ribuan dari {@code Format.ribuan} diabaikan. */
    static int angka(JTextField field, String nama) throws IsianSalah {
        String isi = wajib(field, nama).replace(".", "");
        if (!isi.matches("\\d{1,9}")) {
            throw new IsianSalah(field, nama + " harus berupa angka.");
        }
        return Integer.parseInt(isi);
    }

    static LocalDate tanggal(JTextField field, String nama) throws IsianSalah {
        String isi = wajib(field, nama);
        try {
            return LocalDate.parse(isi, TANGGAL);
        } catch (DateTimeParseException e) {
            throw new IsianSalah(field, "Format " + nama + " salah. Contoh: 05-01-2027.");
        }
    }
}
