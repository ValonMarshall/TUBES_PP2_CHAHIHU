package perpustakaan.model;

/** Akun yang bisa login ke aplikasi. */
public class Pengguna {

    private int idPengguna;
    private final String username;
    private final String kataSandiHash;
    private final String nama;
    private final Peran peran;
    private boolean aktif;

    public Pengguna(int idPengguna, String username, String kataSandiHash, String nama, Peran peran, boolean aktif) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.kataSandiHash = kataSandiHash;
        this.nama = nama;
        this.peran = peran;
        this.aktif = aktif;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public String getKataSandiHash() {
        return kataSandiHash;
    }

    public String getNama() {
        return nama;
    }

    public Peran getPeran() {
        return peran;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
