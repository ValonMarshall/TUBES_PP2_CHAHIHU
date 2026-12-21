package perpustakaan.model;

/** Satu eksemplar di dalam transaksi peminjaman. */
public class DetailPeminjaman {

    private int idDetail;
    private int idPeminjaman;
    private final int idEksemplar;

    public DetailPeminjaman(int idDetail, int idPeminjaman, int idEksemplar) {
        this.idDetail = idDetail;
        this.idPeminjaman = idPeminjaman;
        this.idEksemplar = idEksemplar;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getIdEksemplar() {
        return idEksemplar;
    }
}