package perpustakaan.util;

import java.sql.SQLException;
import perpustakaan.Uji;

/** Uji terjemahan error database menjadi pesan untuk pengguna. */
public class UjiPesanDb {

    public static void main(String[] args) {
        Uji.cek("data ganda",
                PesanDb.terjemahkan(new SQLException("Duplicate", "23000", 1062)).contains("sudah ada"));
        Uji.cek("data masih dipakai",
                PesanDb.terjemahkan(new SQLException("FK", "23000", 1451)).contains("masih dipakai"));
        Uji.cek("server mati",
                PesanDb.terjemahkan(new SQLException("Link failure", "08S01", 0))
                        .contains("Pastikan Laragon sudah berjalan"));
        Uji.cek("kata sandi database salah",
                PesanDb.terjemahkan(new SQLException("Access denied", "28000", 1045)).contains("db.properties"));
        Uji.cek("pesan buatan sendiri diteruskan apa adanya",
                PesanDb.terjemahkan(new SQLException("Eksemplar B-01 sudah tidak tersedia.", "45000", 0))
                        .equals("Eksemplar B-01 sudah tidak tersedia."));
        Uji.cek("isian terlalu panjang",
                PesanDb.terjemahkan(new SQLException("Data too long", "22001", 1406)).contains("terlalu panjang"));
        Uji.cek("aturan tabel dilanggar",
                PesanDb.terjemahkan(new SQLException("Check constraint", "HY000", 3819)).contains("tidak sesuai aturan"));
        Uji.cek("error lain tetap punya pesan",
                !PesanDb.terjemahkan(new SQLException("aneh", "HY000", 9999)).isBlank());
        Uji.selesai();
    }
}
