package perpustakaan.model;


import java.util.Objects;


/**
 * Data umum anggota perpustakaan. Aturan yang berbeda antara siswa dan guru
 * (batas pinjam, lama pinjam, tarif denda) diisi oleh kelas turunannya.
 */
public abstract class Anggota {


    private int idAnggota;
    private String noInduk;
    private String nama;
    private String email;
    private StatusAnggota status = StatusAnggota.AKTIF;


    protected Anggota(int idAnggota, String noInduk, String nama, String email) {
        this.idAnggota = idAnggota;
        this.noInduk = noInduk;
        this.nama = nama;
        this.email = email;
    }


    /** Jenis anggota, dipakai saat menyimpan ke database. */
    public abstract JenisAnggota getJenis();


    /** Jumlah buku paling banyak yang boleh dipinjam sekaligus. */
    public abstract int getBatasPinjam();


    /** Lama pinjam dalam hari. */
    public abstract int getLamaPinjam();


    /** Denda per buku per hari terlambat, dalam rupiah. */
    public abstract int getTarifDenda();


    /** Denda keterlambatan satu buku, dalam rupiah. */
    public final int hitungDenda(int hariTerlambat) {
        if (hariTerlambat < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif");
        }
        return hariTerlambat * getTarifDenda();
    }


    /** Menangguhkan anggota karena punya denda. Hanya berlaku untuk anggota aktif. */
    public void tangguhkan() {
        if (status != StatusAnggota.AKTIF) {
            throw new IllegalStateException("Hanya anggota aktif yang bisa ditangguhkan");
        }
        status = StatusAnggota.DITANGGUHKAN;
    }


    /** Mengaktifkan anggota kembali. */
    public void aktifkan() {
        status = StatusAnggota.AKTIF;
    }


    /** Menonaktifkan anggota, misalnya siswa yang sudah lulus. */
    public void nonaktifkan() {
        status = StatusAnggota.NONAKTIF;
    }


    /** Mengisi status apa adanya saat data dibaca dari database. */
    public void setStatusDariDatabase(StatusAnggota status) {
        this.status = Objects.requireNonNull(status, "status");
    }


    public StatusAnggota getStatus() {
        return status;
    }


    public int getIdAnggota() {
        return idAnggota;
    }


    public void setIdAnggota(int idAnggota) {
        this.idAnggota = idAnggota;
    }


    public String getNoInduk() {
        return noInduk;
    }


    public void setNoInduk(String noInduk) {
        this.noInduk = noInduk;
    }


    public String getNama() {
        return nama;
    }


    public void setNama(String nama) {
        this.nama = nama;
    }


    /** Email boleh null. */
    public String getEmail() {
        return email;
    }


    public void setEmail(String email) {
        this.email = email;
    }
}
