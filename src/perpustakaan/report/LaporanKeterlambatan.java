package perpustakaan.report;


import static perpustakaan.view.ModelTabel.kolom;


import java.time.LocalDate;
import java.util.List;
import perpustakaan.model.BarisKeterlambatan;
import perpustakaan.util.Format;
import perpustakaan.view.ModelTabel;


/**
 * Laporan 2: keterlambatan anggota (siswa per kelas, atau semua termasuk guru),
 * dengan total buku terlambat dan total denda keterlambatan. Buku yang belum
 * kembali memakai denda perkiraan sampai hari ini.
 */
public class LaporanKeterlambatan implements Laporan {


    private final String kelas;
    private final ModelTabel<BarisKeterlambatan> model = new ModelTabel<>(List.of(
            kolom("Kelas", String.class, b -> b.kelas() == null ? "-" : b.kelas()),
            kolom("No Induk", String.class, BarisKeterlambatan::noInduk),
            kolom("Nama", String.class, BarisKeterlambatan::namaAnggota),
            kolom("Jenis", String.class, b -> b.jenis().name()),
            kolom("Judul Buku", String.class, BarisKeterlambatan::judul),
            kolom("Jatuh Tempo", LocalDate.class, BarisKeterlambatan::tanggalJatuhTempo),
            kolom("Tanggal Kembali", String.class, b -> b.tanggalKembali() == null ? "Belum kembali"
                    : Format.tanggal(b.tanggalKembali())),
            kolom("Hari Terlambat", Integer.class, BarisKeterlambatan::hariTerlambat),
            kolom("Denda (Rp)", Integer.class, BarisKeterlambatan::dendaTerlambat)));


    /** {@code kelas} null berarti semua anggota. */
    public LaporanKeterlambatan(String kelas, List<BarisKeterlambatan> data) {
        this.kelas = kelas;
        model.setData(data);
    }


    public int getTotalBuku() {
        return model.getRowCount();
    }


    public int getTotalDenda() {
        return model.getData().stream().mapToInt(BarisKeterlambatan::dendaTerlambat).sum();
    }


    @Override
    public String getJudul() {
        return "Laporan Keterlambatan Anggota";
    }


    @Override
    public String getParameter() {
        return kelas == null ? "Semua anggota (siswa dan guru)" : "Siswa kelas " + kelas;
    }


    @Override
    public ModelTabel<BarisKeterlambatan> getModel() {
        return model;
    }


    @Override
    public String getRingkasan() {
        return "Total buku terlambat: " + getTotalBuku() + "    Total denda keterlambatan: "
                + Format.rupiah(getTotalDenda());
    }
}
