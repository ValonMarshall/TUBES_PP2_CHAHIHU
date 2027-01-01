package perpustakaan.report;

import static perpustakaan.view.ModelTabel.kolom;

import java.time.LocalDate;
import java.util.List;
import perpustakaan.model.BarisPeminjaman;
import perpustakaan.util.Format;
import perpustakaan.view.ModelTabel;

/** Laporan 1: peminjaman per periode, dengan total transaksi dan total buku. */
public class LaporanPeminjaman implements Laporan {

    private final LocalDate awal;
    private final LocalDate akhir;
    private final ModelTabel<BarisPeminjaman> model = new ModelTabel<>(List.of(
            kolom("ID", Integer.class, BarisPeminjaman::idPeminjaman),
            kolom("Tanggal Pinjam", LocalDate.class, BarisPeminjaman::tanggalPinjam),
            kolom("No Induk", String.class, BarisPeminjaman::noInduk),
            kolom("Nama Anggota", String.class, BarisPeminjaman::namaAnggota),
            kolom("Jenis", String.class, b -> b.jenis().name()),
            kolom("Jumlah Buku", Integer.class, BarisPeminjaman::jumlahBuku),
            kolom("Tanggal Kembali", String.class, b -> b.tanggalKembali() == null ? "Belum dikembalikan"
                    : Format.tanggal(b.tanggalKembali()))));

    public LaporanPeminjaman(LocalDate awal, LocalDate akhir, List<BarisPeminjaman> data) {
        this.awal = awal;
        this.akhir = akhir;
        model.setData(data);
    }

    public int getTotalTransaksi() {
        return model.getRowCount();
    }

    public int getTotalBuku() {
        return model.getData().stream().mapToInt(BarisPeminjaman::jumlahBuku).sum();
    }

    @Override
    public String getJudul() {
        return "Laporan Peminjaman Buku";
    }

    @Override
    public String getParameter() {
        return "Periode " + Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir);
    }

    @Override
    public ModelTabel<BarisPeminjaman> getModel() {
        return model;
    }

    @Override
    public String getRingkasan() {
        return "Total transaksi: " + getTotalTransaksi() + "    Total buku: " + getTotalBuku();
    }
}