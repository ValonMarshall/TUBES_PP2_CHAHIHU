package perpustakaan.dao;


import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import perpustakaan.model.BarisKeterlambatan;
import perpustakaan.model.Denda;
import perpustakaan.model.JenisAnggota;
import perpustakaan.model.KondisiKembali;
import perpustakaan.model.Pengembalian;
import perpustakaan.util.KoneksiDb;


/** Implementasi {@link PengembalianDao} untuk MySQL. */
public class PengembalianDaoMysql implements PengembalianDao {


    private static final int DUPLIKAT = 1062;


    @Override
    public void simpan(int idAnggota, List<Pengembalian> daftar) throws SQLException {
        String sqlKembali = "INSERT INTO pengembalian (id_detail, id_pengguna, tanggal_kembali, kondisi) VALUES (?, ?, ?, ?)";
        String sqlEksemplar = "UPDATE eksemplar SET status = ? WHERE status = 'DIPINJAM' AND id_eksemplar = "
                + "(SELECT id_eksemplar FROM detail_peminjaman WHERE id_detail = ?)";
        String sqlDenda = "INSERT INTO denda (id_pengembalian, jenis, jumlah) VALUES (?, ?, ?)";
        String sqlTangguhkan = "UPDATE anggota SET status = 'DITANGGUHKAN' WHERE id_anggota = ? AND status = 'AKTIF'";
        try (Connection c = KoneksiDb.buka()) {
            c.setAutoCommit(false);
            try (PreparedStatement psKembali = c.prepareStatement(sqlKembali, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement psEksemplar = c.prepareStatement(sqlEksemplar);
                    PreparedStatement psDenda = c.prepareStatement(sqlDenda);
                    PreparedStatement psTangguhkan = c.prepareStatement(sqlTangguhkan)) {
                boolean adaDenda = false;
                for (Pengembalian k : daftar) {
                    psKembali.setInt(1, k.getIdDetail());
                    psKembali.setInt(2, k.getIdPengguna());
                    psKembali.setDate(3, Date.valueOf(k.getTanggalKembali()));
                    psKembali.setString(4, k.getKondisi().name());
                    psKembali.executeUpdate();
                    try (ResultSet kunci = psKembali.getGeneratedKeys()) {
                        if (!kunci.next()) {
                            throw new SQLException("ID pengembalian baru tidak tersedia.");
                        }
                        k.setIdPengembalian(kunci.getInt(1));
                    }
                    psEksemplar.setString(1, k.getKondisi() == KondisiKembali.HILANG ? "HILANG" : "TERSEDIA");
                    psEksemplar.setInt(2, k.getIdDetail());
                    if (psEksemplar.executeUpdate() != 1) {
                        throw new DataBerubahException("Status eksemplar sudah berubah. Muat ulang lalu coba lagi.");
                    }
                    for (Denda d : k.getDenda()) {
                        psDenda.setInt(1, k.getIdPengembalian());
                        psDenda.setString(2, d.getJenis().name());
                        psDenda.setInt(3, d.getJumlah());
                        psDenda.executeUpdate();
                        adaDenda = true;
                    }
                }
                if (adaDenda) {
                    psTangguhkan.setInt(1, idAnggota);
                    psTangguhkan.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                Rollback.denganPenyebab(c, e);
                if (e instanceof SQLException s && s.getErrorCode() == DUPLIKAT) {
                    throw new DataBerubahException("Buku ini sudah dikembalikan sebelumnya. Muat ulang daftar pinjaman.");
                }
                throw e;
            }
        }
    }


    @Override
    public List<BarisKeterlambatan> laporanKeterlambatan(String kelas, LocalDate hariIni) throws SQLException {
        String hari = "DATEDIFF(COALESCE(k.tanggal_kembali, ?), p.tanggal_jatuh_tempo)";
        String sql = "SELECT a.kelas, a.no_induk, a.nama, a.jenis, b.judul, p.tanggal_jatuh_tempo, k.tanggal_kembali, "
                + hari + " AS hari, dn.jumlah "
                + "FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                + "JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar JOIN buku b ON b.id_buku = e.id_buku "
                + "LEFT JOIN pengembalian k ON k.id_detail = d.id_detail "
                + "LEFT JOIN denda dn ON dn.id_pengembalian = k.id_pengembalian AND dn.jenis = 'TERLAMBAT' "
                + "WHERE (? IS NULL OR a.kelas = ?) AND " + hari + " > 0 "
                + "ORDER BY a.jenis, a.kelas, a.nama, p.tanggal_jatuh_tempo";
        List<BarisKeterlambatan> hasil = new ArrayList<>();
        try (Connection c = KoneksiDb.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(hariIni));
            ps.setString(2, kelas);
            ps.setString(3, kelas);
            ps.setDate(4, Date.valueOf(hariIni));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date kembali = rs.getDate("tanggal_kembali");
                    int jumlahHari = rs.getInt("hari");
                    JenisAnggota jenis = JenisAnggota.valueOf(rs.getString("jenis"));
                    // Buku yang belum kembali belum punya denda tercatat, jadi dendanya diperkirakan sampai hari ini.
                    int denda = kembali == null ? AnggotaDaoMysql.contoh(jenis).hitungDenda(jumlahHari)
                            : rs.getInt("jumlah");
                    hasil.add(new BarisKeterlambatan(rs.getString("kelas"), rs.getString("no_induk"),
                            rs.getString("nama"), jenis, rs.getString("judul"), rs.getDate("tanggal_jatuh_tempo").toLocalDate(),
                            kembali == null ? null : kembali.toLocalDate(), jumlahHari, denda));
                }
            }
        }
        return hasil;
    }
}
