package perpustakaan.util;


import java.sql.SQLException;


/** Mengubah error database menjadi pesan yang bisa dipahami petugas. */
public final class PesanDb {


    /** SQLState untuk pesan buatan aplikasi sendiri, diteruskan apa adanya. */
    public static final String STATE_PESAN_APLIKASI = "45000";


    private PesanDb() {
    }


    /** Pesan singkat untuk ditampilkan di layar. */
    public static String terjemahkan(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (STATE_PESAN_APLIKASI.equals(state) && e.getMessage() != null) {
            return e.getMessage();
        }
        if (state.startsWith("08")) {
            return "Tidak bisa terhubung ke MySQL. Pastikan Laragon sudah berjalan.";
        }
        switch (e.getErrorCode()) {
            case 1062:
                return "Data sudah ada. Periksa kembali isian yang harus unik.";
            case 1451:
                return "Data tidak bisa dihapus karena masih dipakai data lain.";
            case 1452:
                return "Data yang dirujuk tidak ditemukan.";
            case 1406:
                return "Isian terlalu panjang untuk disimpan.";
            case 3819:
                return "Data tidak sesuai aturan tabel. Periksa kembali isian.";
            case 1045:
                return "Username atau kata sandi database salah. Periksa db.properties.";
            case 1049:
                return "Database belum ada. Impor database/schema.sql terlebih dahulu.";
            default:
                return "Terjadi kesalahan database: " + e.getMessage();
        }
    }
}

