package perpustakaan.view;


import static perpustakaan.view.ModelTabel.kolom;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import perpustakaan.model.Anggota;
import perpustakaan.model.Denda;
import perpustakaan.model.KondisiKembali;
import perpustakaan.model.Pengguna;
import perpustakaan.model.PinjamanAktif;
import perpustakaan.util.Format;


/**
 * Proses 3: pengembalian buku. Buku hilang dicatat dari form ini juga. Daftar
 * awal berisi semua buku yang sedang dipinjam; pencarian menyaringnya per anggota.
 */
class PanelPengembalian extends JPanel {


    private static final long serialVersionUID = 1L;


    private static final String INFO_AWAL = "Semua anggota. Cari anggota untuk melihat pinjamannya saja.";


    /** Anggota pemilik buku yang dipilih dan perkiraan dendanya, untuk ditanyakan sebelum disimpan. */
    private record Rencana(Anggota anggota, Map<Integer, KondisiKembali> pilihan, int perkiraan) {
    }


    final JTextField isianNoInduk = new JTextField(14);
    final JButton tombolCari = new JButton("Cari Anggota");
    final JButton tombolSemua = new JButton("Tampilkan Semua");
    final JLabel infoAnggota = Ui.kotakInfo(INFO_AWAL);
    final transient ModelTabel<PinjamanAktif> model = new ModelTabel<>(List.of(
            kolom("Kode", String.class, PinjamanAktif::kodeEksemplar),
            kolom("Judul", String.class, PinjamanAktif::judul),
            kolom("No Induk", String.class, PinjamanAktif::noInduk),
            kolom("Peminjam", String.class, PinjamanAktif::namaAnggota),
            kolom("Tanggal Pinjam", LocalDate.class, PinjamanAktif::tanggalPinjam),
            kolom("Jatuh Tempo", LocalDate.class, PinjamanAktif::tanggalJatuhTempo),
            kolom("Harga Buku (Rp)", Integer.class, PinjamanAktif::hargaBuku)));
    final JTable tabel = Ui.tabel(model);
    final JButton tombolKembali = new JButton("Kembalikan Buku Terpilih");
    final JButton tombolHilang = new JButton("Laporkan Buku Terpilih Hilang");
    final JLabel pesan = Ui.labelPesan();
    transient Ui.Penanya penanya = Ui::tanya;
    /** Anggota hasil pencarian. Null berarti daftar berisi semua anggota. */
    transient Anggota anggota;


    private final transient Layanan layanan;
    private final transient Pengguna petugas;
    private transient List<String> kamus = List.of();


    PanelPengembalian(Layanan layanan, Pengguna petugas) {
        super(new BorderLayout(8, 8));
        this.layanan = layanan;
        this.petugas = petugas;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        tabel.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);


        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris1.add(new JLabel("No induk / nama anggota:"));
        baris1.add(isianNoInduk);
        baris1.add(tombolCari);
        baris1.add(tombolSemua);
        JPanel baris2 = new JPanel(new BorderLayout());
        baris2.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        baris2.add(infoAnggota, BorderLayout.CENTER);
        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 2));
        atas.add(baris1);
        atas.add(baris2);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombolKembali);
        bawah.add(tombolHilang);


        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);


        tombolCari.addActionListener(e -> cari());
        isianNoInduk.addActionListener(e -> cari());
        Ui.saran(isianNoInduk, () -> kamus, this::cari);
        tombolSemua.addActionListener(e -> {
            isianNoInduk.setText("");
            anggota = null;
            infoAnggota.setText(INFO_AWAL);
            muatPinjaman("");
        });
        tombolKembali.addActionListener(e -> proses(KondisiKembali.BAIK));
        tombolHilang.addActionListener(e -> proses(KondisiKembali.HILANG));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                muatPinjaman("");
                muatKamus();
            }
        });
        muatPinjaman("");
        muatKamus();
    }


    private void muatKamus() {
        Pekerja.jalankan(pesan, "Daftar anggota gagal dimuat: ", () -> layanan.anggota().cari(""),
                semua -> kamus = semua.stream().map(a -> a.getNoInduk() + " - " + a.getNama()).toList());
    }


    private void cari() {
        String noInduk;
        try {
            // Saran berbentuk "no induk - nama"; yang dicari hanya no induknya.
            noInduk = Ui.wajib(isianNoInduk, "No induk").split(" - ")[0].trim();
        } catch (IsianSalah e) {
            Ui.gagal(pesan, e);
            return;
        }
        Pekerja.jalankan(pesan, () -> layanan.anggota().cariNoInduk(noInduk), a -> {
            anggota = a;
            infoAnggota.setText(a.getNama() + " (" + a.getJenis() + ", " + a.getStatus() + ")");
            muatPinjaman("");
        }, tombolCari);
    }


    /** Pinjaman anggota hasil pencarian, atau semua pinjaman jika belum ada anggota yang dicari. */
    private void muatPinjaman(String awalanGagal) {
        Integer idAnggota = anggota == null ? null : anggota.getIdAnggota();
        Pekerja.jalankan(pesan, awalanGagal, () -> idAnggota == null ? layanan.pengembalian().semuaPinjamanAktif()
                : layanan.pengembalian().pinjamanAktif(idAnggota), daftar -> {
                    model.setData(daftar);
                    if (awalanGagal.isEmpty()) {
                        if (daftar.isEmpty()) {
                            Ui.gagal(pesan, idAnggota == null ? "Tidak ada buku yang sedang dipinjam."
                                    : "Anggota ini tidak sedang meminjam buku.");
                        } else {
                            Ui.bersih(pesan);
                        }
                    }
                });
    }


    private void proses(KondisiKembali kondisi) {
        int[] baris = tabel.getSelectedRows();
        if (baris.length == 0) {
            Ui.gagal(pesan, "Pilih buku di tabel terlebih dahulu.");
            return;
        }
        List<PinjamanAktif> dipilih = new ArrayList<>();
        for (int b : baris) {
            dipilih.add(model.getBaris(tabel.convertRowIndexToModel(b)));
        }
        if (dipilih.stream().map(PinjamanAktif::noInduk).distinct().count() > 1) {
            Ui.gagal(pesan, "Pilih buku milik satu anggota saja.");
            return;
        }
        String noInduk = dipilih.get(0).noInduk();
        // simpan() dijalankan setelah pekerjaan ini selesai, agar tombol tidak aktif lagi saat penyimpanan berjalan.
        Pekerja.jalankan(pesan, () -> {
            Anggota pemilik = layanan.anggota().cariNoInduk(noInduk);
            Map<Integer, KondisiKembali> pilihan = new HashMap<>();
            int perkiraan = 0;
            for (PinjamanAktif p : dipilih) {
                pilihan.put(p.idDetail(), kondisi);
                perkiraan += layanan.pengembalian().hitungDenda(pemilik, p, kondisi).stream()
                        .mapToInt(Denda::getJumlah).sum();
            }
            return new Rencana(pemilik, pilihan, perkiraan);
        }, rencana -> SwingUtilities.invokeLater(() -> simpan(rencana, kondisi)), tombolKembali, tombolHilang);
    }


    private void simpan(Rencana rencana, KondisiKembali kondisi) {
        String keadaan = kondisi == KondisiKembali.HILANG ? "hilang" : "dikembalikan";
        if (!penanya.tanya(this, rencana.pilihan().size() + " buku milik " + rencana.anggota().getNama() + " dicatat "
                + keadaan + ". Total denda: " + Format.rupiah(rencana.perkiraan()) + ". Lanjutkan?")) {
            return;
        }
        int idAnggota = rencana.anggota().getIdAnggota();
        Pekerja.jalankan(pesan, () -> layanan.pengembalian().kembalikan(petugas, idAnggota, rencana.pilihan()),
                total -> {
                    Ui.berhasil(pesan, "Pengembalian tersimpan. Total denda " + Format.rupiah(total) + "."
                            + (total > 0 ? " Anggota ditangguhkan sampai denda lunas." : ""));
                    muatPinjaman("Pengembalian tersimpan, tetapi daftar gagal dimuat ulang: ");
                }, tombolKembali, tombolHilang);
    }
}
