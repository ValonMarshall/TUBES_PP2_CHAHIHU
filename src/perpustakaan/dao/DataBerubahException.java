package perpustakaan.dao;

import java.sql.SQLException;
import perpustakaan.util.PesanDb;

/**
 * Data berubah di tengah penyimpanan, misalnya eksemplar sudah dipinjam
 * petugas lain. Pesannya ditampilkan apa adanya oleh {@link PesanDb}.
 */
public class DataBerubahException extends SQLException {

    private static final long serialVersionUID = 1L;

    public DataBerubahException(String pesan) {
        super(pesan, PesanDb.STATE_PESAN_APLIKASI);
    }
}
