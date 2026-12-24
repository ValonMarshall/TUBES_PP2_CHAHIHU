package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Anggota;
import perpustakaan.model.Guru;
import perpustakaan.model.JenisAnggota;
import perpustakaan.model.Siswa;
import perpustakaan.model.StatusAnggota;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link AnggotaDao} untuk MySQL. */
public class AnggotaDaoMysql implements AnggotaDao {

    private static final String KOLOM = "SELECT id_anggota, no_induk, nama, jenis, kelas, email, status "
            + "FROM anggota ";

    @Override
    public int simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (no_induk, nama, jenis, kelas, email, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, a);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Anggota tidak tersimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("ID anggota baru tidak tersedia.");
                }
                a.setIdAnggota(kunci.getInt(1));
                return a.getIdAnggota();
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET no_induk = ?, nama = ?, jenis = ?, kelas = ?, email = ?, status = ? "
                + "WHERE id_anggota = ?";
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, a);
            ps.setInt(7, a.getIdAnggota());
            if (ps.executeUpdate() != 1) {
                throw new DataBerubahException("Anggota tidak ditemukan. Muat ulang daftar anggota.");
            }
        }
    }

    @Override
    public Optional<Anggota> cariId(int idAnggota) throws SQLException {
        return satu("WHERE id_anggota = ?", idAnggota);
    }

    @Override
    public Optional<Anggota> cariNoInduk(String noInduk) throws SQLException {
        return satu("WHERE no_induk = ?", noInduk);
    }

    @Override
    public boolean adaNoInduk(String noInduk, int kecualiId) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM anggota WHERE no_induk = ? AND id_anggota <> ?")) {
            ps.setString(1, noInduk);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Anggota> cari(String kataKunci) throws SQLException {
        String sql = KOLOM + "WHERE nama LIKE ? ESCAPE '!' OR no_induk LIKE ? ESCAPE '!' ORDER BY nama";
        List<Anggota> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = Like.mengandung(kataKunci);
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(baca(rs));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<String> daftarKelas() throws SQLException {
        List<String> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT DISTINCT kelas FROM anggota WHERE jenis = 'SISWA' ORDER BY kelas");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(rs.getString(1));
            }
        }
        return hasil;
    }

    private Optional<Anggota> satu(String where, Object nilai) throws SQLException {
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(KOLOM + where)) {
            ps.setObject(1, nilai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        }
    }

    private static void isi(PreparedStatement ps, Anggota a) throws SQLException {
        ps.setString(1, a.getNoInduk());
        ps.setString(2, a.getNama());
        ps.setString(3, a.getJenis().name());
        ps.setString(4, a instanceof Siswa s ? s.getKelas() : null);
        ps.setString(5, a.getEmail());
        ps.setString(6, a.getStatus().name());
    }

    /** Objek kosong sesuai jenis, untuk memakai aturan siswa atau guru (misalnya tarif denda). */
    static Anggota contoh(JenisAnggota jenis) {
        return jenis == JenisAnggota.SISWA ? new Siswa(0, "", "", null, "") : new Guru(0, "", "", null);
    }

    /** Baris SISWA menjadi objek Siswa, baris GURU menjadi objek Guru. */
    static Anggota baca(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_anggota");
        String noInduk = rs.getString("no_induk");
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        Anggota a = JenisAnggota.valueOf(rs.getString("jenis")) == JenisAnggota.SISWA
                ? new Siswa(id, noInduk, nama, email, rs.getString("kelas"))
                : new Guru(id, noInduk, nama, email);
        a.setStatusDariDatabase(StatusAnggota.valueOf(rs.getString("status")));
        return a;
    }
}
