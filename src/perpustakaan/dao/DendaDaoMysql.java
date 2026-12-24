package perpustakaan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.DendaTertunggak;
import perpustakaan.model.JenisAnggota;
import perpustakaan.model.JenisDenda;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link DendaDao} untuk MySQL. */
public class DendaDaoMysql implements DendaDao {

    /** Menghubungkan denda sampai ke anggota pemiliknya. */
    static final String SAMPAI_ANGGOTA = "FROM denda dn JOIN pengembalian k ON k.id_pengembalian = dn.id_pengembalian "
            + "JOIN detail_peminjaman d ON d.id_detail = k.id_detail "
            + "JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman ";

    @Override
    public boolean adaBelumLunas(int idAnggota) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 " + SAMPAI_ANGGOTA + "WHERE p.id_anggota = ? AND dn.tanggal_lunas IS NULL LIMIT 1")) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<DendaTertunggak> cariBelumLunas(String kataKunci) throws SQLException {
        String sql = "SELECT dn.id_denda, a.id_anggota, a.no_induk, a.nama, a.jenis, b.judul, dn.jenis, dn.jumlah, "
                + "DATEDIFF(k.tanggal_kembali, p.tanggal_jatuh_tempo) "
                + SAMPAI_ANGGOTA + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar JOIN buku b ON b.id_buku = e.id_buku "
                + "WHERE dn.tanggal_lunas IS NULL AND (a.nama LIKE ? ESCAPE '!' OR a.no_induk LIKE ? ESCAPE '!') "
                + "ORDER BY a.nama, dn.id_denda";
        List<DendaTertunggak> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = Like.mengandung(kataKunci);
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JenisDenda jenis = JenisDenda.valueOf(rs.getString(7));
                    hasil.add(new DendaTertunggak(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                            JenisAnggota.valueOf(rs.getString(5)), rs.getString(6), jenis,
                            jenis == JenisDenda.TERLAMBAT ? rs.getInt(9) : null, rs.getInt(8), false));
                }
            }
        }
        return hasil;
    }

    @Override
    public List<DendaTertunggak> cariBerjalan(String kataKunci, LocalDate hariIni) throws SQLException {
        String sql = "SELECT a.id_anggota, a.no_induk, a.nama, a.jenis, b.judul, DATEDIFF(?, p.tanggal_jatuh_tempo) "
                + PeminjamanDaoMysql.AKTIF.replace("LEFT JOIN",
                        "JOIN anggota a ON a.id_anggota = p.id_anggota JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar "
                        + "JOIN buku b ON b.id_buku = e.id_buku LEFT JOIN")
                + "AND p.tanggal_jatuh_tempo < ? AND (a.nama LIKE ? ESCAPE '!' OR a.no_induk LIKE ? ESCAPE '!') "
                + "ORDER BY a.nama, p.tanggal_jatuh_tempo";
        List<DendaTertunggak> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            String pola = Like.mengandung(kataKunci);
            ps.setDate(1, Date.valueOf(hariIni));
            ps.setDate(2, Date.valueOf(hariIni));
            ps.setString(3, pola);
            ps.setString(4, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JenisAnggota jenisAnggota = JenisAnggota.valueOf(rs.getString(4));
                    int hari = rs.getInt(6);
                    hasil.add(new DendaTertunggak(0, rs.getInt(1), rs.getString(2), rs.getString(3), jenisAnggota,
                            rs.getString(5), JenisDenda.TERLAMBAT, hari,
                            AnggotaDaoMysql.contoh(jenisAnggota).hitungDenda(hari), true));
                }
            }
        }
        return hasil;
    }

    @Override
    public void lunasi(int idDenda, int idPengguna, LocalDate tanggal) throws SQLException {
        String sqlLunas = "UPDATE denda SET tanggal_lunas = ?, id_pengguna_pelunas = ? "
                + "WHERE id_denda = ? AND tanggal_lunas IS NULL";
        String sqlPemilik = "SELECT p.id_anggota " + SAMPAI_ANGGOTA + "WHERE dn.id_denda = ?";
        String sqlAktifkan = "UPDATE anggota SET status = 'AKTIF' WHERE id_anggota = ? AND status = 'DITANGGUHKAN' "
                + "AND NOT EXISTS (SELECT 1 " + SAMPAI_ANGGOTA + "WHERE p.id_anggota = ? AND dn.tanggal_lunas IS NULL)";
        try (Connection c = KoneksiDb.buka()) {
            c.setAutoCommit(false);
            try (PreparedStatement psLunas = c.prepareStatement(sqlLunas);
                    PreparedStatement psPemilik = c.prepareStatement(sqlPemilik);
                    PreparedStatement psAktifkan = c.prepareStatement(sqlAktifkan)) {
                psLunas.setDate(1, Date.valueOf(tanggal));
                psLunas.setInt(2, idPengguna);
                psLunas.setInt(3, idDenda);
                if (psLunas.executeUpdate() != 1) {
                    throw new DataBerubahException("Denda ini sudah lunas. Muat ulang daftar denda.");
                }
                psPemilik.setInt(1, idDenda);
                int idAnggota;
                try (ResultSet rs = psPemilik.executeQuery()) {
                    rs.next();
                    idAnggota = rs.getInt(1);
                }
                psAktifkan.setInt(1, idAnggota);
                psAktifkan.setInt(2, idAnggota);
                psAktifkan.executeUpdate();
                c.commit();
            } catch (SQLException | RuntimeException e) {
                Rollback.denganPenyebab(c, e);
                throw e;
            }
        }
    }
}
