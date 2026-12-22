package perpustakaan.service;

/** Masukan atau aturan bisnis dilanggar. Pesannya langsung ditampilkan ke petugas. */
public class ValidasiException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidasiException(String pesan) {
        super(pesan);
    }
}
