package perpustakaan.view;

import static perpustakaan.view.ModelTabel.kolom;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import perpustakaan.model.Anggota;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;

/** Proses 2: peminjaman. Petugas memilih anggota, lalu memasukkan kode eksemplar satu per satu. */
class PanelPeminjaman extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Hasil pencarian anggota: anggota, jumlah buku yang sedang dipinjamnya, dan semua pinjaman aktif. */
    private record DataAnggota(Anggota anggota, int jumlahDipinjam, List<PinjamanAktif> semuaAktif) {
    }

    final JTextField isianNoInduk = new JTextField(14);
    final JButton tombolCariAnggota = new JButton("Cari Anggota");
    final JLabel infoAnggota = Ui.kotakInfo("Belum ada anggota dipilih.");
    final JTextField isianKode = new JTextField(10);
    final JButton tombolTambah = new JButton("Tambah ke Daftar");
    final JButton tombolSimpan = new JButton("Simpan Peminjaman");
    final transient ModelTabel<Eksemplar> modelDipilih = new ModelTabel<>(List.of(
            kolom("Kode Eksemplar", String.class, Eksemplar::getKodeEksemplar),
            kolom("Rak", String.class, Eksemplar::getLokasiRak),
            kolom("Aksi", String.class, e -> "Hapus")));
    final JTable tabelDipilih = Ui.tabel(modelDipilih);
    final transient ModelTabel<PinjamanAktif> modelAktif = new ModelTabel<>(List.of(
            kolom("Kode", String.class, PinjamanAktif::kodeEksemplar),
            kolom("Judul", String.class, PinjamanAktif::judul),
            kolom("Peminjam", String.class, PinjamanAktif::namaAnggota),
            kolom("Tanggal Pinjam", LocalDate.class, PinjamanAktif::tanggalPinjam),
            kolom("Jatuh Tempo", LocalDate.class, PinjamanAktif::tanggalJatuhTempo)));
    final JTable tabelAktif = Ui.tabel(modelAktif);
    final JLabel pesan = Ui.labelPesan();
    transient Anggota anggota;

    private final transient Layanan layanan;
    private final transient Pengguna petugas;
    private transient List<String> kamus = List.of();

    PanelPeminjaman(Layanan layanan, Pengguna petugas) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        this.petugas = petugas;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris1.add(new JLabel("No induk / nama anggota:"));
        baris1.add(isianNoInduk);
        baris1.add(tombolCariAnggota);
        JPanel baris2 = new JPanel(new BorderLayout());
        baris2.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        baris2.add(infoAnggota, BorderLayout.CENTER);
        JPanel baris3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris3.add(new JLabel("Kode eksemplar:"));
        baris3.add(isianKode);
        baris3.add(tombolTambah);
        JPanel atas = new JPanel(new GridLayout(3, 1, 0, 2));
        atas.add(baris1);
        atas.add(baris2);
        atas.add(baris3);

        Ui.tombolDiTabel(tabelDipilih, 2);
        JPanel tombolBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombolBawah.add(tombolSimpan);
        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setBorder(BorderFactory.createTitledBorder("Buku yang akan dipinjam"));
        kiri.add(new JScrollPane(tabelDipilih), BorderLayout.CENTER);
        kiri.add(tombolBawah, BorderLayout.SOUTH);
        JScrollPane gulirAktif = new JScrollPane(tabelAktif);
        gulirAktif.setBorder(BorderFactory.createTitledBorder("Buku yang sedang dipinjam (semua anggota)"));
        JPanel tengah = new JPanel(new GridLayout(1, 2, 8, 8));
        tengah.add(kiri);
        tengah.add(gulirAktif);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);

        tombolCariAnggota.addActionListener(e -> cariAnggota());
        isianNoInduk.addActionListener(e -> cariAnggota());
        Ui.saran(isianNoInduk, () -> kamus, this::cariAnggota);
        tombolTambah.addActionListener(e -> tambah());
        isianKode.addActionListener(e -> tambah());
        tombolSimpan.addActionListener(e -> simpan());
        tabelDipilih.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelDipilih.rowAtPoint(e.getPoint());
                if (baris >= 0 && tabelDipilih.convertColumnIndexToModel(tabelDipilih.columnAtPoint(e.getPoint())) == 2) {
                    hapus(tabelDipilih.convertRowIndexToModel(baris));
                }
            }
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatAwal();
            }
        });
        muatAwal();
    }

    /** Daftar semua pinjaman aktif dan saran anggota, dimuat ulang setiap menu dibuka. */
    private void muatAwal() {
        Pekerja.jalankan(pesan, "Daftar pinjaman gagal dimuat: ", () -> layanan.peminjaman().semuaPinjamanAktif(),
                modelAktif::setData);
        Pekerja.jalankan(pesan, "Daftar anggota gagal dimuat: ", () -> layanan.anggota().cari(""),
                semua -> kamus = semua.stream().map(a -> a.getNoInduk() + " - " + a.getNama()).toList());
    }

    private void cariAnggota() {
        String noInduk;
        try {
            // Saran berbentuk "no induk - nama"; yang dicari hanya no induknya.
            noInduk = Ui.wajib(isianNoInduk, "No induk").split(" - ")[0].trim();
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        anggota = null;
        modelDipilih.setData(List.of());
        Pekerja.jalankan(pesan, () -> muatData(noInduk), data -> {
            tampilkan(data);
            Ui.bersih(pesan);
            isianKode.requestFocusInWindow();
        }, tombolCariAnggota);
    }

    private DataAnggota muatData(String noInduk) throws Exception {
        Anggota a = layanan.anggota().cariNoInduk(noInduk);
        return new DataAnggota(a, layanan.peminjaman().pinjamanAktif(a.getIdAnggota()).size(),
                layanan.peminjaman().semuaPinjamanAktif());
    }

    private void tampilkan(DataAnggota data) {
        anggota = data.anggota();
        modelAktif.setData(data.semuaAktif());
        infoAnggota.setText(anggota.getNama() + " (" + anggota.getJenis() + ", " + anggota.getStatus() + ") - meminjam "
                + data.jumlahDipinjam() + " dari " + anggota.getBatasPinjam() + " buku, lama pinjam "
                + anggota.getLamaPinjam() + " hari");
    }

    private void tambah() {
        if (anggota == null) {
            Ui.gagal(pesan, "Cari anggota terlebih dahulu.");
            return;
        }
        String kode;
        try {
            kode = Ui.wajib(isianKode, "Kode eksemplar");
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        if (modelDipilih.getData().stream().anyMatch(e -> e.getKodeEksemplar().equalsIgnoreCase(kode))) {
            Ui.gagal(pesan, "Eksemplar " + kode + " sudah ada di daftar.");
            return;
        }
        Pekerja.jalankan(pesan, () -> layanan.peminjaman().cariTersedia(kode), eksemplar -> {
            List<Eksemplar> daftar = new ArrayList<>(modelDipilih.getData());
            daftar.add(eksemplar);
            modelDipilih.setData(daftar);
            isianKode.setText("");
            Ui.bersih(pesan);
        }, tombolTambah);
    }

    /** Menghapus satu buku dari daftar yang akan dipinjam (tombol Hapus di barisnya). */
    void hapus(int barisModel) {
        List<Eksemplar> daftar = new ArrayList<>(modelDipilih.getData());
        daftar.remove(barisModel);
        modelDipilih.setData(daftar);
    }

    private void simpan() {
        if (anggota == null) {
            Ui.gagal(pesan, "Cari anggota terlebih dahulu.");
            return;
        }
        int idAnggota = anggota.getIdAnggota();
        String noInduk = anggota.getNoInduk();
        List<String> kode = modelDipilih.getData().stream().map(Eksemplar::getKodeEksemplar).toList();
        Pekerja.jalankan(pesan, () -> layanan.peminjaman().pinjam(petugas, idAnggota, kode), id -> {
            Ui.berhasil(pesan, "Peminjaman tersimpan (nomor " + id + "). Jatuh tempo tampil di tabel kanan.");
            modelDipilih.setData(List.of());
            Pekerja.jalankan(pesan, "Peminjaman tersimpan, tetapi data anggota gagal dimuat ulang: ",
                    () -> muatData(noInduk), this::tampilkan);
        }, tombolSimpan);
    }
}
