package perpustakaan.view;

import static perpustakaan.view.ModelTabel.kolom;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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
import perpustakaan.model.Buku;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.Format;

/**
 * Data buku dan eksemplar, sekaligus pencarian buku (F5). Untuk petugas hanya
 * bagian pencarian yang tampil; form ubah data khusus admin.
 */
class PanelBuku extends JPanel {

    private static final long serialVersionUID = 1L;

    final JTextField isianCari = new JTextField(18);
    final JButton tombolCari = new JButton("Cari");
    final JButton tombolSemua = new JButton("Tampilkan Semua");
    final transient ModelTabel<Buku> model = new ModelTabel<>(List.of(
            kolom("ISBN", String.class, b -> Format.isbn(b.getIsbn())),
            kolom("Judul", String.class, Buku::getJudul),
            kolom("Penulis", String.class, Buku::getPenulis),
            kolom("Penerbit", String.class, Buku::getPenerbit),
            kolom("Tahun", Integer.class, Buku::getTahunTerbit),
            kolom("Kategori", String.class, Buku::getKategori),
            kolom("Harga (Rp)", Integer.class, Buku::getHarga)));
    final JTable tabel = Ui.tabel(model);
    final JComboBox<String> filterKategori = Ui.filter(tabel, "Kategori", Buku.KATEGORI);
    final transient ModelTabel<Eksemplar> modelEksemplar = new ModelTabel<>(List.of(
            kolom("Kode", String.class, Eksemplar::getKodeEksemplar),
            kolom("Rak", String.class, Eksemplar::getLokasiRak),
            kolom("Status", String.class, e -> e.getStatus().name())));
    final JTable tabelEksemplar = Ui.tabel(modelEksemplar);
    final JTextField isianIsbn = new JTextField();
    final JTextField isianJudul = new JTextField();
    final JTextField isianPenulis = new JTextField();
    final JTextField isianPenerbit = new JTextField();
    final JTextField isianTahun = new JTextField();
    final JComboBox<String> pilihanKategori = new JComboBox<>(Buku.KATEGORI.toArray(new String[0]));
    final JTextField isianHarga = new JTextField();
    final JButton tombolBaru = new JButton("Buat Baru");
    final JButton tombolSimpan = new JButton("Simpan");
    final JTextField isianKode = new JTextField();
    final JTextField isianRak = new JTextField();
    final JButton tombolTambahEksemplar = new JButton("Tambah Eksemplar");
    /** Satu tombol: "Tandai Rusak" untuk eksemplar tersedia, "Sudah Diperbaiki" untuk eksemplar rusak. */
    final JButton tombolStatusEksemplar = new JButton("Tandai Rusak");
    final JLabel pesan = Ui.labelPesan();

    private final transient Layanan layanan;
    private transient List<String> kamus = List.of();
    private int idTerpilih;

    PanelBuku(Layanan layanan, boolean bolehUbah) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari judul / penulis / ISBN:"));
        cari.add(isianCari);
        cari.add(tombolCari);
        cari.add(tombolSemua);
        cari.add(new JLabel("   Kategori:"));
        cari.add(filterKategori);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(cari, BorderLayout.CENTER);
        if (bolehUbah) {
            atas.add(tombolBaru, BorderLayout.EAST);
        }
        JScrollPane gulirEksemplar = new JScrollPane(tabelEksemplar);
        gulirEksemplar.setBorder(BorderFactory.createTitledBorder("Eksemplar buku terpilih"));
        JPanel tengah = new JPanel(new GridLayout(2, 1, 4, 4));
        tengah.add(new JScrollPane(tabel));
        tengah.add(gulirEksemplar);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        if (bolehUbah) {
            add(formUbah(), BorderLayout.EAST);
        }

        tombolCari.addActionListener(e -> muat(""));
        isianCari.addActionListener(e -> muat(""));
        tombolSemua.addActionListener(e -> {
            isianCari.setText("");
            filterKategori.setSelectedItem(Ui.SEMUA);
            muat("");
        });
        Ui.saran(isianCari, () -> kamus, () -> muat(""));
        Ui.formatOtomatis(isianIsbn, 13, Format::isbn);
        Ui.formatOtomatis(isianHarga, 8, Format::ribuan);
        tombolBaru.addActionListener(e -> kosongkan());
        tombolSimpan.addActionListener(e -> simpan());
        tombolTambahEksemplar.addActionListener(e -> tambahEksemplar());
        tombolStatusEksemplar.addActionListener(e -> ubahEksemplar());
        tabelEksemplar.getSelectionModel().addListSelectionListener(e -> aturTombolEksemplar());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Buku b = Ui.terpilih(tabel, model);
            if (!e.getValueIsAdjusting() && b != null) {
                isiForm(b);
                muatEksemplar(b.getIdBuku());
            }
        });
        aturTombolEksemplar();
        muat("");
    }

    private JPanel formUbah() {
        JPanel tombolBuku = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolBuku.add(tombolSimpan);
        JPanel buku = new JPanel(new BorderLayout(4, 4));
        buku.setBorder(BorderFactory.createTitledBorder("Data buku"));
        buku.add(Ui.form("ISBN (boleh kosong)", isianIsbn, "Judul", isianJudul, "Penulis", isianPenulis,
                "Penerbit", isianPenerbit, "Tahun terbit", isianTahun, "Kategori", pilihanKategori,
                "Harga (Rp), contoh 100.000", isianHarga), BorderLayout.NORTH);
        buku.add(tombolBuku, BorderLayout.CENTER);
        JPanel tombolEksemplar = new JPanel(new GridLayout(0, 1, 4, 4));
        tombolEksemplar.add(tombolTambahEksemplar);
        tombolEksemplar.add(tombolStatusEksemplar);
        JPanel eksemplar = new JPanel(new BorderLayout(4, 4));
        eksemplar.setBorder(BorderFactory.createTitledBorder("Eksemplar"));
        eksemplar.add(Ui.form("Kode, contoh B001-03", isianKode, "Lokasi rak", isianRak), BorderLayout.NORTH);
        eksemplar.add(tombolEksemplar, BorderLayout.SOUTH);
        JPanel kanan = new JPanel(new BorderLayout(4, 4));
        kanan.add(buku, BorderLayout.NORTH);
        kanan.add(eksemplar, BorderLayout.CENTER);
        JPanel luar = new JPanel(new BorderLayout());
        luar.add(kanan, BorderLayout.NORTH);
        return luar;
    }

    private void muat(String awalanGagal) {
        String kataKunci = isianCari.getText();
        Pekerja.jalankan(pesan, awalanGagal, () -> layanan.buku().cari(kataKunci), hasil -> {
            model.setData(hasil);
            modelEksemplar.setData(List.of());
            if (kataKunci.isBlank()) {
                List<String> semua = new ArrayList<>();
                hasil.forEach(b -> {
                    semua.add(b.getJudul());
                    semua.add(b.getPenulis());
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

    private void muatEksemplar(int idBuku) {
        Pekerja.jalankan(pesan, () -> layanan.buku().eksemplarDariBuku(idBuku), daftar -> {
            modelEksemplar.setData(daftar);
            aturTombolEksemplar();
        });
    }

    private void simpan() {
        Buku b;
        try {
            String judul = Ui.wajib(isianJudul, "Judul");
            String penulis = Ui.wajib(isianPenulis, "Penulis");
            String penerbit = Ui.wajib(isianPenerbit, "Penerbit");
            int tahun = Ui.angka(isianTahun, "Tahun terbit");
            int harga = Ui.angka(isianHarga, "Harga");
            b = new Buku(idTerpilih, isianIsbn.getText(), judul, penulis, penerbit, tahun,
                    (String) pilihanKategori.getSelectedItem(), harga);
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        boolean baru = idTerpilih == 0;
        Pekerja.jalankan(pesan, () -> {
            if (baru) {
                layanan.buku().simpanBaru(b);
            } else {
                layanan.buku().ubah(b);
            }
            return b;
        }, tersimpan -> {
            Ui.berhasil(pesan, "Buku tersimpan.");
            idTerpilih = tersimpan.getIdBuku();
            muat("Data tersimpan, tetapi daftar gagal dimuat ulang: ");
        }, tombolSimpan);
    }

    private void tambahEksemplar() {
        if (idTerpilih == 0) {
            Ui.gagal(pesan, "Pilih atau simpan buku terlebih dahulu.");
            return;
        }
        String kode;
        String rak;
        try {
            kode = Ui.wajib(isianKode, "Kode eksemplar");
            rak = Ui.wajib(isianRak, "Lokasi rak");
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        int idBuku = idTerpilih;
        Pekerja.jalankan(pesan, () -> layanan.buku().tambahEksemplar(idBuku, kode, rak), id -> {
            Ui.berhasil(pesan, "Eksemplar ditambahkan.");
            isianKode.setText("");
            muatEksemplar(idBuku);
        }, tombolTambahEksemplar);
    }

    private void ubahEksemplar() {
        Eksemplar e = Ui.terpilih(tabelEksemplar, modelEksemplar);
        if (e == null) {
            Ui.gagal(pesan, "Pilih eksemplar di tabel terlebih dahulu.");
            return;
        }
        boolean perbaiki = e.getStatus() == StatusEksemplar.RUSAK;
        Pekerja.jalankan(pesan, () -> {
            if (perbaiki) {
                layanan.buku().perbaiki(e.getIdEksemplar());
            } else {
                layanan.buku().tandaiRusak(e.getIdEksemplar());
            }
            return e;
        }, x -> {
            Ui.berhasil(pesan, "Status eksemplar diubah.");
            muatEksemplar(e.getIdBuku());
        }, tombolStatusEksemplar);
    }

    /** Teks tombol mengikuti eksemplar yang dipilih. Eksemplar dipinjam atau hilang tidak bisa diubah di sini. */
    private void aturTombolEksemplar() {
        Eksemplar e = Ui.terpilih(tabelEksemplar, modelEksemplar);
        StatusEksemplar status = e == null ? null : e.getStatus();
        tombolStatusEksemplar.setText(status == StatusEksemplar.RUSAK ? "Sudah Diperbaiki" : "Tandai Rusak");
        tombolStatusEksemplar.setEnabled(status == StatusEksemplar.TERSEDIA || status == StatusEksemplar.RUSAK);
    }

    private void isiForm(Buku b) {
        idTerpilih = b.getIdBuku();
        isianIsbn.setText(b.getIsbn() == null ? "" : b.getIsbn());
        isianJudul.setText(b.getJudul());
        isianPenulis.setText(b.getPenulis());
        isianPenerbit.setText(b.getPenerbit());
        isianTahun.setText(String.valueOf(b.getTahunTerbit()));
        pilihanKategori.setSelectedItem(b.getKategori());
        isianHarga.setText(String.valueOf(b.getHarga()));
    }

    private void kosongkan() {
        idTerpilih = 0;
        tabel.clearSelection();
        modelEksemplar.setData(List.of());
        aturTombolEksemplar();
        for (JTextField f : new JTextField[] {isianIsbn, isianJudul, isianPenulis, isianPenerbit, isianTahun,
            isianHarga, isianKode, isianRak}) {
            f.setText("");
        }
        Ui.bersih(pesan);
        isianJudul.requestFocusInWindow();
    }
}
