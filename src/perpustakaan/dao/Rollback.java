package perpustakaan.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Pembantu transaksi untuk implementasi DAO (pola Modul 12). */
final class Rollback {
    private Rollback() {
    }

    /** Membatalkan transaksi tanpa menghilangkan penyebab kegagalan awal. */
    static void denganPenyebab(Connection koneksi, Exception penyebab) {
        try {
            koneksi.rollback();
        } catch (SQLException gagalRollback) {
            penyebab.addSuppressed(gagalRollback);
        }
    }
}
