package perpustakaan;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import perpustakaan.util.KoneksiDb;


/**
 * Pembantu uji database. {@link #reset()} mengimpor ulang schema.sql dan
 * data_uji.sql sehingga setiap kelas uji mulai dari data yang sama.
 * Jangan dijalankan pada database yang berisi data asli.
 */
public final class DbUji {


    private DbUji() {
    }


    /** Menghapus dan membuat ulang database, lalu mengisi data uji. */
    public static void reset() throws SQLException, IOException {
        try (Connection c = KoneksiDb.buka(); Statement st = c.createStatement()) {
            for (String file : new String[] {"database/schema.sql", "database/data_uji.sql"}) {
                for (String sql : pecah(Files.readString(Path.of(file), StandardCharsets.UTF_8))) {
                    st.execute(sql);
                }
            }
        }
    }


    /** Memecah isi file SQL menjadi perintah. Baris komentar "--" diabaikan. */
    static String[] pecah(String isi) {
        StringBuilder tanpaKomentar = new StringBuilder();
        for (String baris : isi.split("\\R")) {
            if (!baris.trim().startsWith("--")) {
                tanpaKomentar.append(baris).append('\n');
            }
        }
        return java.util.Arrays.stream(tanpaKomentar.toString().split(";\\s*\\n"))
                .map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new);
    }


    /** Menjalankan query yang menghasilkan satu nilai, misalnya COUNT(*). */
    public static Object nilai(String sql, Object... parameter) throws SQLException {
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        }
    }


    /** Menjalankan INSERT, UPDATE, atau DELETE untuk menyiapkan kondisi uji. */
    public static int ubah(String sql, Object... parameter) throws SQLException {
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            return ps.executeUpdate();
        }
    }
}

