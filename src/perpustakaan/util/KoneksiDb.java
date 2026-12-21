package perpustakaan.util;


import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


/** Membuka koneksi MySQL dengan kredensial dari db.properties. */
public final class KoneksiDb {


    private static final Path KONFIGURASI = Path.of("db.properties");


    private KoneksiDb() {
    }


    /** Membuka koneksi baru memakai db.properties di folder kerja. */
    public static Connection buka() throws SQLException {
        return buka(KONFIGURASI);
    }


    /** Membuka koneksi baru memakai file konfigurasi tertentu. */
    public static Connection buka(Path fileKonfigurasi) throws SQLException {
        Properties p = baca(fileKonfigurasi);
        String url = p.getProperty("db.url", "").trim();
        if (url.isEmpty()) {
            throw new SQLException("Isian db.url di " + fileKonfigurasi + " belum diisi.",
                    PesanDb.STATE_PESAN_APLIKASI);
        }
        return DriverManager.getConnection(url, p.getProperty("db.user", ""), p.getProperty("db.password", ""));
    }


    private static Properties baca(Path file) throws SQLException {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
            return p;
        } catch (NoSuchFileException e) {
            throw new SQLException("File " + file + " tidak ditemukan. Salin db.properties.example menjadi "
                    + "db.properties, lalu isi kata sandinya.", PesanDb.STATE_PESAN_APLIKASI, e);
        } catch (IOException e) {
            throw new SQLException("File " + file + " tidak bisa dibaca: " + e.getMessage(),
                    PesanDb.STATE_PESAN_APLIKASI, e);
        }
    }
}
