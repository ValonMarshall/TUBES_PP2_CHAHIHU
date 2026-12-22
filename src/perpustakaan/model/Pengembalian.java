package perpustakaan.model;


import java.time.LocalDate;
import java.util.List;
import java.util.Objects;


/** Pengembalian satu buku, termasuk buku hilang, beserta dendanya jika ada. */
public class Pengembalian {


    private int idPengembalian;
    private final int idDetail;
    private final int idPengguna;
    private final LocalDate tanggalKembali;
    private final KondisiKembali kondisi;
    private final List<Denda> denda;


    public Pengembalian(int idPengembalian, int idDetail, int idPengguna, LocalDate tanggalKembali,
            KondisiKembali kondisi, List<Denda> denda) {
        this.idPengembalian = idPengembalian;
        this.idDetail = idDetail;
        this.idPengguna = idPengguna;
        this.tanggalKembali = Objects.requireNonNull(tanggalKembali, "tanggalKembali");
        this.kondisi = Objects.requireNonNull(kondisi, "kondisi");
        this.denda = List.copyOf(denda);
    }


    public int getIdPengembalian() {
        return idPengembalian;
    }


    public void setIdPengembalian(int idPengembalian) {
        this.idPengembalian = idPengembalian;
    }


    public int getIdDetail() {
        return idDetail;
    }


    public int getIdPengguna() {
        return idPengguna;
    }


    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }


    public KondisiKembali getKondisi() {
        return kondisi;
    }


    /** Denda yang timbul dari pengembalian ini, bisa kosong. */
    public List<Denda> getDenda() {
        return denda;
    }
}
