package perpustakaan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.Buku;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link BukuDao} untuk MySQL. */
public class BukuDaoMysql implements BukuDao {

    @Override
    public int simpan(Buku b) throws SQLException {
        String sql = "INSERT INTO buku (isbn, judul, penulis, penerbit, tahun_terbit, kategori, harga) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, b);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Buku tidak tersimpan.");
            }
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("ID buku baru tidak tersedia.");
                }
                b.setIdBuku(kunci.getInt(1));
                return b.getIdBuku();
            }
        }
    }

    @Override
    public void ubah(Buku b) throws SQLException {
        String sql = "UPDATE buku SET isbn = ?, judul = ?, penulis = ?, penerbit = ?, tahun_terbit = ?, kategori = ?, "
                + "harga = ? WHERE id_buku = ?";
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, b);
            ps.setInt(8, b.getIdBuku());
            if (ps.executeUpdate() != 1) {
                throw new DataBerubahException("Buku tidak ditemukan. Muat ulang daftar buku.");
            }
        }
    }

    @Override
    public boolean adaIsbn(String isbn, int kecualiId) throws SQLException {
        if (isbn == null) {
            return false;
        }
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement("SELECT 1 FROM buku WHERE isbn = ? AND id_buku <> ?")) {
            ps.setString(1, isbn);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Buku> cari(String kataKunci) throws SQLException {
        String sql = "SELECT id_buku, isbn, judul, penulis, penerbit, tahun_terbit, kategori, harga FROM buku "
                + "WHERE judul LIKE ? ESCAPE '!' OR penulis LIKE ? ESCAPE '!' OR isbn LIKE ? ESCAPE '!' ORDER BY judul";
        List<Buku> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = Like.mengandung(kataKunci);
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Buku(rs.getInt("id_buku"), rs.getString("isbn"), rs.getString("judul"),
                            rs.getString("penulis"), rs.getString("penerbit"), rs.getInt("tahun_terbit"),
                            rs.getString("kategori"), rs.getInt("harga")));
                }
            }
        }
        return hasil;
    }

    private static void isi(PreparedStatement ps, Buku b) throws SQLException {
        ps.setString(1, b.getIsbn());
        ps.setString(2, b.getJudul());
        ps.setString(3, b.getPenulis());
        ps.setString(4, b.getPenerbit());
        ps.setInt(5, b.getTahunTerbit());
        ps.setString(6, b.getKategori());
        ps.setInt(7, b.getHarga());
    }
}
