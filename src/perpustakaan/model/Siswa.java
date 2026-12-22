package perpustakaan.model;


/** Anggota siswa: 3 buku, 7 hari, denda Rp500 per buku per hari. */
public class Siswa extends Anggota {


    private String kelas;


    public Siswa(int idAnggota, String noInduk, String nama, String email, String kelas) {
        super(idAnggota, noInduk, nama, email);
        this.kelas = kelas;
    }


    @Override
    public JenisAnggota getJenis() {
        return JenisAnggota.SISWA;
    }


    @Override
    public int getBatasPinjam() {
        return 3;
    }


    @Override
    public int getLamaPinjam() {
        return 7;
    }


    @Override
    public int getTarifDenda() {
        return 500;
    }


    public String getKelas() {
        return kelas;
    }


    public void setKelas(String kelas) {
        this.kelas = kelas;
    }
}
