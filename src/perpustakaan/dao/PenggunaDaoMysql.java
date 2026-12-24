package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Peran;
import perpustakaan.model.Pengguna;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link PenggunaDao} untuk MySQL. */
public class PenggunaDaoMysql implements PenggunaDao {

    private static final String KOLOM = "SELECT id_pengguna, username, kata_sandi_hash, nama, peran, aktif FROM pengguna ";

    @Override
    public Optional<Pengguna> cariUsername(String username) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(KOLOM + "WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Pengguna> semua() throws SQLException {
        List<Pengguna> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(KOLOM + "ORDER BY username");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
        }
        return hasil;
    }

    @Override
    public int simpan(Pengguna p) throws SQLException {
        String sql = "INSERT INTO pengguna (username, kata_sandi_hash, nama, peran, aktif) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getKataSandiHash());
            ps.setString(3, p.getNama());
            ps.setString(4, p.getPeran().name());
            ps.setBoolean(5, p.isAktif());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Akun tidak tersimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("ID akun baru tidak tersedia.");
                }
                p.setIdPengguna(kunci.getInt(1));
                return p.getIdPengguna();
            }
        }
    }

    @Override
    public void ubahAktif(int idPengguna, boolean aktif) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement("UPDATE pengguna SET aktif = ? WHERE id_pengguna = ?")) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPengguna);
            if (ps.executeUpdate() != 1) {
                throw new DataBerubahException("Akun tidak ditemukan.");
            }
        }
    }

    private static Pengguna baca(ResultSet rs) throws SQLException {
        return new Pengguna(rs.getInt("id_pengguna"), rs.getString("username"), rs.getString("kata_sandi_hash"),
                rs.getString("nama"), Peran.valueOf(rs.getString("peran")), rs.getBoolean("aktif"));
    }
}
