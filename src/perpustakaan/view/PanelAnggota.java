package perpustakaan.view;

import static perpustakaan.view.ModelTabel.kolom;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.JenisAnggota;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;

/** Proses 1: pendaftaran, ubah data, dan pencarian anggota. */
class PanelAnggota extends JPanel {

    private static final long serialVersionUID = 1L;

    final JTextField isianCari = new JTextField(18);
    final JButton tombolCari = new JButton("Cari");
    final JButton tombolSemua = new JButton("Tampilkan Semua");
    final transient ModelTabel<Anggota> model = new ModelTabel<>(List.of(
            kolom("No Induk", String.class, Anggota::getNoInduk),
            kolom("Nama", String.class, Anggota::getNama),
            kolom("Jenis", String.class, a -> a.getJenis().name()),
            kolom("Kelas", String.class, a -> a instanceof Siswa s ? s.getKelas() : "-"),
            kolom("Email", String.class, a -> a.getEmail() == null ? "" : a.getEmail()),
            kolom("Status", String.class, a -> a.getStatus().name())));
    final JTable tabel = Ui.tabel(model);
    final JComboBox<String> filterJenis = Ui.filter(tabel, "Jenis", List.of("SISWA", "GURU"));
    final JComboBox<JenisAnggota> pilihanJenis = new JComboBox<>(JenisAnggota.values());
    final JTextField isianNoInduk = new JTextField();
    final JTextField isianNama = new JTextField();
    final JTextField isianEmail = new JTextField();
    final JComboBox<String> pilihanTingkat = new JComboBox<>(new String[] {"X", "XI", "XII"});
    final JComboBox<String> pilihanJurusan = new JComboBox<>(new String[] {"IPA", "IPS", "BAHASA"});
    final JComboBox<String> pilihanUrutan = new JComboBox<>(new String[] {"1", "2", "3", "4", "5", "6", "7", "8", "9"});
    final JPanel isianKelas = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    final JButton tombolBaru = new JButton("Buat Baru");
    final JButton tombolSimpan = new JButton("Simpan");
    /** Satu tombol untuk ubah status. Teksnya mengikuti status anggota yang dipilih. */
    final JButton tombolStatus = new JButton("Nonaktifkan");
    final JLabel pesan = Ui.labelPesan();
    transient Ui.Penanya penanya = Ui::tanya;

    private final transient Layanan layanan;
    private transient List<String> kamus = List.of();
    private int idTerpilih;

    PanelAnggota(Layanan layanan) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari nama / no induk:"));
        cari.add(isianCari);
        cari.add(tombolCari);
        cari.add(tombolSemua);
        cari.add(new JLabel("   Jenis:"));
        cari.add(filterJenis);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(cari, BorderLayout.CENTER);
        atas.add(tombolBaru, BorderLayout.EAST);

        isianKelas.add(pilihanTingkat);
        isianKelas.add(pilihanJurusan);
        isianKelas.add(pilihanUrutan);
        JPanel form = Ui.form("Jenis", pilihanJenis, "No induk (NIS/NIP)", isianNoInduk, "Nama", isianNama,
                "Email (boleh kosong)", isianEmail, "Kelas (tingkat, jurusan, urutan)", isianKelas);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(tombolSimpan);
        tombol.add(tombolStatus);
        JPanel kanan = new JPanel(new BorderLayout(4, 4));
        kanan.setBorder(BorderFactory.createTitledBorder("Data anggota"));
        kanan.add(form, BorderLayout.NORTH);
        kanan.add(tombol, BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        tombolCari.addActionListener(e -> muat(""));
        isianCari.addActionListener(e -> muat(""));
        tombolSemua.addActionListener(e -> {
            isianCari.setText("");
            filterJenis.setSelectedItem(Ui.SEMUA);
            muat("");
        });
        Ui.saran(isianCari, () -> kamus, () -> muat(""));
        tombolBaru.addActionListener(e -> kosongkan());
        tombolSimpan.addActionListener(e -> simpan());
        tombolStatus.addActionListener(e -> ubahStatus());
        pilihanJenis.addActionListener(e -> aturJenis());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Anggota a = Ui.terpilih(tabel, model);
            if (!e.getValueIsAdjusting() && a != null) {
                isiForm(a);
            }
        });
        aturJenis();
        aturTombolStatus(null);
        muat("");
    }

    /** Memuat daftar anggota sesuai kata kunci. {@code awalanGagal} kosong berarti pencarian biasa. */
    private void muat(String awalanGagal) {
        String kataKunci = isianCari.getText();
        Pekerja.jalankan(pesan, awalanGagal, () -> layanan.anggota().cari(kataKunci), hasil -> {
            model.setData(hasil);
            aturTombolStatus(Ui.terpilih(tabel, model));
            if (kataKunci.isBlank()) {
                List<String> semua = new ArrayList<>();
                hasil.forEach(a -> {
                    semua.add(a.getNama());
                    semua.add(a.getNoInduk());
                });
                kamus = semua;
            }
            if (awalanGagal.isEmpty()) {
                if (hasil.isEmpty()) {
                    Ui.gagal(pesan, "Data tidak ditemukan.");
                } else {
                    Ui.bersih(pesan);
                }
            }
        }, tombolCari);
    }

    private void simpan() {
        Anggota a;
        try {
            String noInduk = Ui.wajib(isianNoInduk, "No induk");
            if (!noInduk.matches("\\d+")) {
                throw new IsianSalah(isianNoInduk, "No induk harus berupa angka.");
            }
            String nama = Ui.wajib(isianNama, "Nama");
            String email = isianEmail.getText();
            if (pilihanJenis.getSelectedItem() == JenisAnggota.SISWA) {
                a = new Siswa(idTerpilih, noInduk, nama, email, kelas());
            } else {
                a = new Guru(idTerpilih, noInduk, nama, email);
            }
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        boolean baru = idTerpilih == 0;
        Pekerja.jalankan(pesan, () -> {
            if (baru) {
                layanan.anggota().daftar(a);
            } else {
                layanan.anggota().ubah(a);
            }
            return a;
        }, tersimpan -> {
            Ui.berhasil(pesan, "Anggota tersimpan.");
            idTerpilih = tersimpan.getIdAnggota();
            pilihanJenis.setEnabled(false);
            muat("Data tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolSimpan);
    }

    /** Kelas dari tiga pilihan, contoh "XI IPA 2". */
    String kelas() {
        return pilihanTingkat.getSelectedItem() + " " + pilihanJurusan.getSelectedItem() + " "
                + pilihanUrutan.getSelectedItem();
    }

    /** Mengisi tiga pilihan kelas dari teks seperti "XI IPA 2". Bagian yang belum ada di pilihan ditambahkan. */
    void aturKelas(String kelas) {
        String[] bagian = kelas == null ? new String[0] : kelas.trim().split("\\s+");
        if (bagian.length != 3) {
            pilihanTingkat.setSelectedIndex(0);
            pilihanJurusan.setSelectedIndex(0);
            pilihanUrutan.setSelectedIndex(0);
            return;
        }
        pilih(pilihanTingkat, bagian[0]);
        pilih(pilihanJurusan, bagian[1]);
        pilih(pilihanUrutan, bagian[2]);
    }

    private static void pilih(JComboBox<String> kotak, String nilai) {
        boolean ada = false;
        for (int i = 0; i < kotak.getItemCount(); i++) {
            ada |= kotak.getItemAt(i).equals(nilai);
        }
        if (!ada) {
            kotak.addItem(nilai);
        }
        kotak.setSelectedItem(nilai);
    }

    private void ubahStatus() {
        Anggota a = Ui.terpilih(tabel, model);
        if (a == null) {
            Ui.gagal(pesan, "Pilih anggota di tabel terlebih dahulu.");
            return;
        }
        boolean aktifkan = a.getStatus() == StatusAnggota.NONAKTIF;
        String aksi = aktifkan ? "mengaktifkan" : "menonaktifkan";
        if (!penanya.tanya(this, "Yakin " + aksi + " " + a.getNama() + "?")) {
            return;
        }
        Pekerja.jalankan(pesan, () -> {
            if (aktifkan) {
                layanan.anggota().aktifkanKembali(a.getIdAnggota());
            } else {
                layanan.anggota().nonaktifkan(a.getIdAnggota());
            }
            return a;
        }, x -> {
            Ui.berhasil(pesan, "Status anggota diubah.");
            muat("Status tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolStatus);
    }

    /** Aktif: tombol Nonaktifkan. Nonaktif: tombol Aktifkan. Ditangguhkan: tidak bisa diubah sampai denda lunas. */
    private void aturTombolStatus(Anggota a) {
        StatusAnggota status = a == null ? null : a.getStatus();
        tombolStatus.setText(status == StatusAnggota.AKTIF || status == null ? "Nonaktifkan" : "Aktifkan");
        tombolStatus.setEnabled(status == StatusAnggota.AKTIF || status == StatusAnggota.NONAKTIF);
        tombolStatus.setToolTipText(status == StatusAnggota.DITANGGUHKAN
                ? "Anggota ditangguhkan aktif kembali setelah dendanya lunas." : null);
    }

    private void isiForm(Anggota a) {
        idTerpilih = a.getIdAnggota();
        pilihanJenis.setSelectedItem(a.getJenis());
        pilihanJenis.setEnabled(false);
        isianNoInduk.setText(a.getNoInduk());
        isianNama.setText(a.getNama());
        isianEmail.setText(a.getEmail() == null ? "" : a.getEmail());
        aturKelas(a instanceof Siswa s ? s.getKelas() : null);
        aturTombolStatus(a);
        Ui.bersih(pesan);
    }

    private void kosongkan() {
        idTerpilih = 0;
        tabel.clearSelection();
        pilihanJenis.setEnabled(true);
        for (JTextField f : new JTextField[] {isianNoInduk, isianNama, isianEmail}) {
            f.setText("");
        }
        aturKelas(null);
        aturTombolStatus(null);
        Ui.bersih(pesan);
        isianNoInduk.requestFocusInWindow();
    }

    /** Hanya isian yang dibutuhkan yang tampil: kelas untuk siswa, tidak ada untuk guru. */
    private void aturJenis() {
        Ui.tampilkanBaris(isianKelas, pilihanJenis.getSelectedItem() == JenisAnggota.SISWA);
    }
}
