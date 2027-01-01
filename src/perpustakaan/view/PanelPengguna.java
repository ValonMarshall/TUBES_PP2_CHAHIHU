package perpustakaan.view;

import static perpustakaan.view.ModelTabel.kolom;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;

/** Kelola akun admin dan petugas. Hanya dibuat untuk admin. */
class PanelPengguna extends JPanel {

    private static final long serialVersionUID = 1L;

    final transient ModelTabel<Pengguna> model = new ModelTabel<>(List.of(
            kolom("Username", String.class, Pengguna::getUsername),
            kolom("Nama", String.class, Pengguna::getNama),
            kolom("Peran", String.class, p -> p.getPeran().name()),
            kolom("Status", String.class, p -> p.isAktif() ? "AKTIF" : "NONAKTIF")));
    final JTable tabel = Ui.tabel(model);
    final JComboBox<String> filterPeran = Ui.filter(tabel, "Peran", List.of("ADMIN", "PETUGAS"));
    final JTextField isianUsername = new JTextField();
    final JTextField isianNama = new JTextField();
    final JComboBox<Peran> pilihanPeran = new JComboBox<>(Peran.values());
    final JPasswordField isianSandi = new JPasswordField();
    final JPasswordField isianUlang = new JPasswordField();
    final JButton tombolBaru = new JButton("Buat Baru");
    final JButton tombolTambah = new JButton("Simpan Akun");
    /** Satu tombol untuk ubah status. Teksnya mengikuti status akun yang dipilih. */
    final JButton tombolStatus = new JButton("Nonaktifkan");
    final JLabel pesan = Ui.labelPesan();

    private final transient Layanan layanan;
    private final transient Pengguna admin;

    PanelPengguna(Layanan layanan, Pengguna admin) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        this.admin = admin;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pilihanPeran.setSelectedItem(Peran.PETUGAS);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Peran:"));
        filter.add(filterPeran);
        filter.add(tombolStatus);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(filter, BorderLayout.CENTER);
        atas.add(tombolBaru, BorderLayout.EAST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tombolTambah);
        JPanel kanan = new JPanel(new BorderLayout(4, 4));
        kanan.setBorder(BorderFactory.createTitledBorder("Akun baru"));
        kanan.add(Ui.form("Peran", pilihanPeran, "Username", isianUsername, "Nama lengkap", isianNama,
                "Kata sandi", isianSandi, "Ulangi kata sandi", isianUlang), BorderLayout.NORTH);
        kanan.add(tombol, BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
        tombolBaru.addActionListener(e -> kosongkan());
        tombolTambah.addActionListener(e -> tambah());
        tombolStatus.addActionListener(e -> ubahAktif());
        tabel.getSelectionModel().addListSelectionListener(e -> aturTombolStatus());
        aturTombolStatus();
        muat("");
    }

    private void muat(String awalanGagal) {
        Pekerja.jalankan(pesan, awalanGagal, () -> layanan.pengguna().semua(admin), daftar -> {
            model.setData(daftar);
            aturTombolStatus();
        });
    }

    private void kosongkan() {
        tabel.clearSelection();
        isianUsername.setText("");
        isianNama.setText("");
        isianSandi.setText("");
        isianUlang.setText("");
        pilihanPeran.setSelectedItem(Peran.PETUGAS);
        Ui.bersih(pesan);
        pilihanPeran.requestFocusInWindow();
    }

    /** Akun aktif: tombol Nonaktifkan. Akun nonaktif: tombol Aktifkan. */
    private void aturTombolStatus() {
        Pengguna p = Ui.terpilih(tabel, model);
        tombolStatus.setText(p == null || p.isAktif() ? "Nonaktifkan" : "Aktifkan");
        tombolStatus.setEnabled(p != null);
    }

    private void tambah() {
        String username;
        String nama;
        try {
            username = Ui.wajib(isianUsername, "Username");
            nama = Ui.wajib(isianNama, "Nama");
            if (isianSandi.getPassword().length == 0) {
                throw new IsianSalah(isianSandi, "Kata sandi wajib diisi.");
            }
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        Peran peran = (Peran) pilihanPeran.getSelectedItem();
        char[] sandi = isianSandi.getPassword();
        char[] ulang = isianUlang.getPassword();
        isianSandi.setText("");
        isianUlang.setText("");
        Pekerja.jalankan(pesan, () -> {
            try {
                return layanan.pengguna().tambah(admin, username, nama, peran, sandi, ulang);
            } finally {
                Arrays.fill(sandi, '\0');
                Arrays.fill(ulang, '\0');
            }
        }, id -> {
            Ui.berhasil(pesan, "Akun " + username + " ditambahkan.");
            isianUsername.setText("");
            isianNama.setText("");
            muat("Akun tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolTambah);
    }

    private void ubahAktif() {
        Pengguna p = Ui.terpilih(tabel, model);
        if (p == null) {
            Ui.gagal(pesan, "Pilih akun di tabel terlebih dahulu.");
            return;
        }
        boolean aktif = !p.isAktif();
        Pekerja.jalankan(pesan, () -> {
            layanan.pengguna().ubahAktif(admin, p.getIdPengguna(), aktif);
            return p;
        }, x -> {
            Ui.berhasil(pesan, "Status akun " + p.getUsername() + " diubah.");
            muat("Status tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolStatus);
    }
}
