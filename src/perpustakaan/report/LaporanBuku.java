package perpustakaan.report;

import static perpustakaan.view.ModelTabel.kolom;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import perpustakaan.model.BarisBukuDipinjam;
import perpustakaan.util.Format;
import perpustakaan.view.ModelTabel;

/** Laporan 3: buku yang dipinjam dalam periode, kategori yang paling sering dipinjam, dan totalnya. */
public class LaporanBuku implements Laporan {

    private final LocalDate awal;
    private final LocalDate akhir;
    private final ModelTabel<BarisBukuDipinjam> model = new ModelTabel<>(List.of(
            kolom("Judul Buku", String.class, BarisBukuDipinjam::judul),
            kolom("Penulis", String.class, BarisBukuDipinjam::penulis),
            kolom("Kategori", String.class, BarisBukuDipinjam::kategori),
            kolom("Jumlah Dipinjam", Integer.class, BarisBukuDipinjam::jumlahDipinjam)));

    public LaporanBuku(LocalDate awal, LocalDate akhir, List<BarisBukuDipinjam> data) {
        this.awal = awal;
        this.akhir = akhir;
        model.setData(data);
    }

    public int getTotalPeminjaman() {
        return model.getData().stream().mapToInt(BarisBukuDipinjam::jumlahDipinjam).sum();
    }

    /** Jumlah peminjaman per kategori, dari yang paling sering. */
    public Map<String, Integer> getPerKategori() {
        Map<String, Integer> jumlah = model.getData().stream().collect(Collectors.groupingBy(
                BarisBukuDipinjam::kategori, Collectors.summingInt(BarisBukuDipinjam::jumlahDipinjam)));
        Map<String, Integer> urut = new LinkedHashMap<>();
        jumlah.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> urut.put(e.getKey(), e.getValue()));
        return urut;
    }

    @Override
    public String getJudul() {
        return "Laporan Buku yang Dipinjam";
    }

    @Override
    public String getParameter() {
        return "Periode " + Format.tanggal(awal) + " s.d. " + Format.tanggal(akhir);
    }

    @Override
    public ModelTabel<BarisBukuDipinjam> getModel() {
        return model;
    }

    @Override
    public String getRingkasan() {
        String kategori = getPerKategori().entrySet().stream().map(e -> e.getKey() + " " + e.getValue())
                .collect(Collectors.joining(", "));
        return "Total peminjaman buku: " + getTotalPeminjaman() + "    Per kategori: "
                + (kategori.isEmpty() ? "-" : kategori);
    }
}