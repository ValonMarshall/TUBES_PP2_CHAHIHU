package perpustakaan.view;

import java.awt.BorderLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Form login (F1). Setelah berhasil, menu utama dibuka sesuai peran. */
public final class FormLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    final JTextField isianUsername = new JTextField(18);
    final JPasswordField isianSandi = new JPasswordField(18);
    final JButton tombolMasuk = new JButton("Masuk");
    final JLabel pesan = Ui.labelPesan();
    transient MenuUtama menu;
    private final transient Layanan layanan;

    public FormLogin(Layanan layanan) {
        super("Login - Perpustakaan Sekolah");
        this.layanan = layanan;
        JLabel judul = new JLabel("Sistem Perpustakaan Sekolah", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(16f));
        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        isi.add(judul, BorderLayout.NORTH);
        isi.add(Ui.form("Username", isianUsername, "Kata sandi", isianSandi), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(tombolMasuk, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        getRootPane().setDefaultButton(tombolMasuk);
        tombolMasuk.addActionListener(e -> masuk());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void masuk() {
        String username;
        try {
            username = Ui.wajib(isianUsername, "Username");
            if (isianSandi.getPassword().length == 0) {
                throw new IsianSalah(isianSandi, "Kata sandi wajib diisi.");
            }
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        char[] sandi = isianSandi.getPassword();
        isianSandi.setText("");
        Pekerja.jalankan(pesan, () -> {
            try {
                return layanan.login().masuk(username, sandi);
            } finally {
                Arrays.fill(sandi, '\0');
            }
        }, pengguna -> {
            Ui.bersih(pesan);
            menu = new MenuUtama(layanan, pengguna, this);
            menu.setVisible(true);
            setVisible(false);
        }, tombolMasuk);
    }

    /** Dipanggil saat pengguna keluar dari menu utama. */
    void tampilkanLagi() {
        isianUsername.setText("");
        isianSandi.setText("");
        Ui.bersih(pesan);
        setVisible(true);
        isianUsername.requestFocusInWindow();
    }
}
