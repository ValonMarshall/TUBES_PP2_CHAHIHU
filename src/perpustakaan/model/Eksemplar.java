package perpustakaan.model;


import java.util.Objects;


/** Salinan fisik buku. Statusnya hanya berubah lewat method yang sah. */
public class Eksemplar {


    private int idEksemplar;
    private final int idBuku;
    private String kodeEksemplar;
    private String lokasiRak;
    private StatusEksemplar status;


    public Eksemplar(int idEksemplar, int idBuku, String kodeEksemplar, String lokasiRak, StatusEksemplar status) {
        this.idEksemplar = idEksemplar;
        this.idBuku = idBuku;
        this.kodeEksemplar = kodeEksemplar;
        this.lokasiRak = lokasiRak;
        this.status = Objects.requireNonNull(status, "status");
    }


    /** TERSEDIA menjadi DIPINJAM. */
    public void pinjam() {
        ubah(StatusEksemplar.TERSEDIA, StatusEksemplar.DIPINJAM);
    }


    /** DIPINJAM menjadi TERSEDIA. */
    public void kembalikan() {
        ubah(StatusEksemplar.DIPINJAM, StatusEksemplar.TERSEDIA);
    }


    /** DIPINJAM menjadi HILANG. */
    public void tandaiHilang() {
        ubah(StatusEksemplar.DIPINJAM, StatusEksemplar.HILANG);
    }


    /** TERSEDIA menjadi RUSAK. */
    public void tandaiRusak() {
        ubah(StatusEksemplar.TERSEDIA, StatusEksemplar.RUSAK);
    }


    /** RUSAK menjadi TERSEDIA, setelah buku diperbaiki. */
    public void perbaiki() {
        ubah(StatusEksemplar.RUSAK, StatusEksemplar.TERSEDIA);
    }


    private void ubah(StatusEksemplar dari, StatusEksemplar menjadi) {
        if (status != dari) {
            throw new IllegalStateException("Eksemplar " + kodeEksemplar + " berstatus " + status
                    + ", tidak bisa diubah menjadi " + menjadi);
        }
        status = menjadi;
    }


    public int getIdEksemplar() {
        return idEksemplar;
    }


    public void setIdEksemplar(int idEksemplar) {
        this.idEksemplar = idEksemplar;
    }


    public int getIdBuku() {
        return idBuku;
    }


    public String getKodeEksemplar() {
        return kodeEksemplar;
    }


    public void setKodeEksemplar(String kodeEksemplar) {
        this.kodeEksemplar = kodeEksemplar;
    }


    public String getLokasiRak() {
        return lokasiRak;
    }


    public void setLokasiRak(String lokasiRak) {
        this.lokasiRak = lokasiRak;
    }


    public StatusEksemplar getStatus() {
        return status;
    }
}
