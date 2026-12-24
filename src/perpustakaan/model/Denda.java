package perpustakaan.model;


import java.time.LocalDate;
import java.util.Objects;


/** Denda keterlambatan atau ganti rugi buku hilang. */
public class Denda {


    private int idDenda;
    private int idPengembalian;
    private final JenisDenda jenis;
    private final int jumlah;
    private final LocalDate tanggalLunas;
    private final Integer idPenggunaPelunas;


    public Denda(int idDenda, int idPengembalian, JenisDenda jenis, int jumlah, LocalDate tanggalLunas,
            Integer idPenggunaPelunas) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah denda harus lebih dari 0");
        }
        this.idDenda = idDenda;
        this.idPengembalian = idPengembalian;
        this.jenis = Objects.requireNonNull(jenis, "jenis");
        this.jumlah = jumlah;
        this.tanggalLunas = tanggalLunas;
        this.idPenggunaPelunas = idPenggunaPelunas;
    }
public boolean isLunas() {
        return tanggalLunas != null;
    }


    public int getIdDenda() {
        return idDenda;
    }


    public void setIdDenda(int idDenda) {
        this.idDenda = idDenda;
    }


    public int getIdPengembalian() {
        return idPengembalian;
    }


    public void setIdPengembalian(int idPengembalian) {
        this.idPengembalian = idPengembalian;
    }


    public JenisDenda getJenis() {
        return jenis;
    }


    /** Jumlah dalam rupiah. */
    public int getJumlah() {
        return jumlah;
    }


    /** Null jika belum lunas. */
    public LocalDate getTanggalLunas() {
        return tanggalLunas;
    }


    /** Null jika belum lunas. */
    public Integer getIdPenggunaPelunas() {
        return idPenggunaPelunas;
    }
}
