package perpustakaan.model;


/** Anggota guru: 5 buku, 14 hari, denda Rp1.000 per buku per hari. */
public class Guru extends Anggota {


    public Guru(int idAnggota, String noInduk, String nama, String email) {
        super(idAnggota, noInduk, nama, email);
    }


    @Override
    public JenisAnggota getJenis() {
        return JenisAnggota.GURU;
    }


    @Override
    public int getBatasPinjam() {
        return 5;
    }


    @Override
    public int getLamaPinjam() {
        return 14;
    }


    @Override
    public int getTarifDenda() {
        return 1000;
    }
}
