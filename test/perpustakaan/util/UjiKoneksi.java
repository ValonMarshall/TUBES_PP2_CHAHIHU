package perpustakaan.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import perpustakaan.Uji;

/**
 * Uji koneksi. Pemeriksaan terakhir butuh MySQL hidup, db.properties yang
 * benar, dan database dari schema.sql.
 */
public class UjiKoneksi {

    public static void main(String[] args) throws Exception {
        try {
            KoneksiDb.buka(Path.of("tidak-ada.properties"));
            Uji.cek("file konfigurasi tidak ada ditolak", false);
        } catch (SQLException e) {
            Uji.cek("file konfigurasi tidak ada memberi petunjuk", e.getMessage().contains("db.properties.example"));
        }

        Path salah = Files.createTempFile("db-salah", ".properties");
        try {
            Files.writeString(salah, "db.url=jdbc:mysql://127.0.0.1:1/perpustakaan_sekolah\n"
                    + "db.user=root\ndb.password=salah\n");
            KoneksiDb.buka(salah);
            Uji.cek("server yang tidak ada ditolak", false);
        } catch (SQLException e) {
            Uji.cek("server yang tidak ada memberi pesan jelas",
                    PesanDb.terjemahkan(e).contains("Pastikan Laragon sudah berjalan"));
        } finally {
            Files.deleteIfExists(salah);
        }

        Path tanpaUrl = Files.createTempFile("db-kosong", ".properties");
        try {
            Files.writeString(tanpaUrl, "db.user=root\n");
            KoneksiDb.buka(tanpaUrl);
            Uji.cek("konfigurasi tanpa db.url ditolak", false);
        } catch (SQLException e) {
            Uji.cek("konfigurasi tanpa db.url memberi pesan jelas", e.getMessage().contains("db.url"));
        } finally {
            Files.deleteIfExists(tanpaUrl);
        }

        try (Connection c = KoneksiDb.buka()) {
            Uji.cek("koneksi dengan db.properties berhasil", c.isValid(2));
        } catch (SQLException e) {
            Uji.cek("koneksi dengan db.properties berhasil (" + PesanDb.terjemahkan(e) + ")", false);
        }
        Uji.selesai();
    }
}
