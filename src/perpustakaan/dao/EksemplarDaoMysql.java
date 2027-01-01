package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link EksemplarDao} untuk MySQL. */
public class EksemplarDaoMysql implements EksemplarDao {

    private static final String KOLOM = "SELECT id_eksemplar, id_buku, kode_eksemplar, lokasi_rak, status FROM eksemplar ";

    @Override
    public int simpan(Eksemplar e) throws SQLException {
        String sql = "INSERT INTO eksemplar (id_buku, kode_eksemplar, lokasi_rak, status) VALUES (?, ?, ?, ?)";
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getIdBuku());
            ps.setString(2, e.getKodeEksemplar());
            ps.setString(3, e.getLokasiRak());
            ps.setString(4, e.getStatus().name());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Eksemplar tidak tersimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("ID eksemplar baru tidak tersedia.");
                }
                e.setIdEksemplar(kunci.getInt(1));
                return e.getIdEksemplar();
            }
        }
    }

    @Override
    public void ubahStatus(int idEksemplar, StatusEksemplar status) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement("UPDATE eksemplar SET status = ? WHERE id_eksemplar = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, idEksemplar);
            if (ps.executeUpdate() != 1) {
                throw new DataBerubahException("Eksemplar tidak ditemukan. Muat ulang daftar eksemplar.");
            }
        }
    }

    @Override
    public boolean adaKode(String kodeEksemplar, int kecualiId) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM eksemplar WHERE kode_eksemplar = ? AND id_eksemplar <> ?")) {
            ps.setString(1, kodeEksemplar);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Eksemplar> cariPerBuku(int idBuku) throws SQLException {
        List<Eksemplar> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(KOLOM + "WHERE id_buku = ? ORDER BY kode_eksemplar")) {
            ps.setInt(1, idBuku);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(baca(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public Optional<Eksemplar> cariId(int idEksemplar) throws SQLException {
        return satu("WHERE id_eksemplar = ?", idEksemplar);
    }

    @Override
    public Optional<Eksemplar> cariKode(String kodeEksemplar) throws SQLException {
        return satu("WHERE kode_eksemplar = ?", kodeEksemplar);
    }

    private Optional<Eksemplar> satu(String where, Object nilai) throws SQLException {
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(KOLOM + where)) {
            ps.setObject(1, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        }
    }

    private static Eksemplar baca(ResultSet rs) throws SQLException {
        return new Eksemplar(rs.getInt("id_eksemplar"), rs.getInt("id_buku"), rs.getString("kode_eksemplar"),
                rs.getString("lokasi_rak"), StatusEksemplar.valueOf(rs.getString("status")));
    }
}
