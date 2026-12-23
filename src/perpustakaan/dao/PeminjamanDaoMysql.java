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
import perpustakaan.model.BarisBukuDipinjam;
import perpustakaan.model.BarisPeminjaman;
import perpustakaan.model.DetailPeminjaman;
import perpustakaan.model.JenisAnggota;
import perpustakaan.model.Peminjaman;
import perpustakaan.model.PinjamanAktif;
import perpustakaan.util.KoneksiDb;

/** Implementasi {@link PeminjamanDao} untuk MySQL. */
public class PeminjamanDaoMysql implements PeminjamanDao {

    /** Detail yang belum punya baris pengembalian berarti bukunya masih dipinjam. */
    static final String AKTIF = "FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
            + "LEFT JOIN pengembalian k ON k.id_detail = d.id_detail WHERE k.id_pengembalian IS NULL ";

    @Override
    public int simpan(Peminjaman peminjaman) throws SQLException {
        String sqlPinjam = "INSERT INTO peminjaman (id_anggota, id_pengguna, tanggal_pinjam, tanggal_jatuh_tempo) "
                + "VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_peminjaman (id_peminjaman, id_eksemplar) VALUES (?, ?)";
        String sqlEksemplar = "UPDATE eksemplar SET status = 'DIPINJAM' WHERE id_eksemplar = ? AND status = 'TERSEDIA'";

        try (Connection c = KoneksiDb.buka()) {
            c.setAutoCommit(false);

            try (PreparedStatement psPinjam = c.prepareStatement(sqlPinjam, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement psDetail = c.prepareStatement(sqlDetail);
                    PreparedStatement psEksemplar = c.prepareStatement(sqlEksemplar)) {

                psPinjam.setInt(1, peminjaman.getIdAnggota());
                psPinjam.setInt(2, peminjaman.getIdPengguna());
                psPinjam.setDate(3, Date.valueOf(peminjaman.getTanggalPinjam()));
                psPinjam.setDate(4, Date.valueOf(peminjaman.getTanggalJatuhTempo()));
                psPinjam.executeUpdate();

                int idBaru;

                try (ResultSet kunci = psPinjam.getGeneratedKeys()) {
                    if (!kunci.next()) {
                        throw new SQLException("ID peminjaman baru tidak tersedia.");
                    }
                    idBaru = kunci.getInt(1);
                }

                for (DetailPeminjaman d : peminjaman.getDetail()) {
                    psEksemplar.setInt(1, d.getIdEksemplar());

                    if (psEksemplar.executeUpdate() != 1) {
                        throw new DataBerubahException("Ada eksemplar yang baru saja dipinjam orang lain. "
                                + "Muat ulang lalu coba lagi.");
                    }

                    psDetail.setInt(1, idBaru);
                    psDetail.setInt(2, d.getIdEksemplar());
                    psDetail.executeUpdate();
                }

                c.commit();
                peminjaman.setIdPeminjaman(idBaru);
                return idBaru;

            } catch (SQLException | RuntimeException e) {
                Rollback.denganPenyebab(c, e);
                throw e;
            }
        }
    }

        @Override
    public int hitungAktif(int idAnggota) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) " + AKTIF + "AND p.id_anggota = ?")) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public boolean adaTerlambat(int idAnggota, LocalDate hariIni) throws SQLException {
        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 " + AKTIF + "AND p.id_anggota = ? AND p.tanggal_jatuh_tempo < ? LIMIT 1")) {

            ps.setInt(1, idAnggota);
            ps.setDate(2, Date.valueOf(hariIni));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<PinjamanAktif> cariAktif(int idAnggota) throws SQLException {
        return aktif("AND p.id_anggota = ? ", idAnggota);
    }

    @Override
    public List<PinjamanAktif> semuaAktif() throws SQLException {
        return aktif("", null);
    }

    /** Buku yang belum dikembalikan, beserta peminjamnya. {@code idAnggota} null berarti semua anggota. */
    private List<PinjamanAktif> aktif(String syarat, Integer idAnggota) throws SQLException {
        String sql = "SELECT d.id_detail, p.id_peminjaman, e.id_eksemplar, e.kode_eksemplar, b.judul, b.harga, "
                + "p.tanggal_pinjam, p.tanggal_jatuh_tempo, a.no_induk, a.nama " + AKTIF.replace("LEFT JOIN",
                        "JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar JOIN buku b ON b.id_buku = e.id_buku "
                                + "JOIN anggota a ON a.id_anggota = p.id_anggota LEFT JOIN")
                + syarat + "ORDER BY p.tanggal_jatuh_tempo, a.nama, e.kode_eksemplar";

        List<PinjamanAktif> hasil = new ArrayList<>();

        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {

            if (idAnggota != null) {
                ps.setInt(1, idAnggota);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new PinjamanAktif(
                            rs.getInt(1),
                            rs.getInt(2),
                            rs.getInt(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getDate(7).toLocalDate(),
                            rs.getDate(8).toLocalDate(),
                            rs.getString(9),
                            rs.getString(10)
                    ));
                }
            }
        }

        return hasil;
    }

        @Override
    public List<BarisPeminjaman> laporanPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.id_peminjaman, p.tanggal_pinjam, a.no_induk, a.nama, a.jenis, COUNT(d.id_detail), "
                + "COUNT(k.id_pengembalian), MAX(k.tanggal_kembali) "
                + "FROM peminjaman p JOIN anggota a ON a.id_anggota = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.id_peminjaman = p.id_peminjaman "
                + "LEFT JOIN pengembalian k ON k.id_detail = d.id_detail "
                + "WHERE p.tanggal_pinjam BETWEEN ? AND ? "
                + "GROUP BY p.id_peminjaman, p.tanggal_pinjam, a.no_induk, a.nama, a.jenis "
                + "ORDER BY p.tanggal_pinjam, p.id_peminjaman";

        List<BarisPeminjaman> hasil = new ArrayList<>();

        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int jumlah = rs.getInt(6);

                    // Transaksi dianggap kembali jika semua bukunya sudah kembali; tanggalnya yang terakhir.
                    Date kembali = rs.getInt(7) == jumlah ? rs.getDate(8) : null;

                    hasil.add(new BarisPeminjaman(
                            rs.getInt(1),
                            rs.getDate(2).toLocalDate(),
                            rs.getString(3),
                            rs.getString(4),
                            JenisAnggota.valueOf(rs.getString(5)),
                            jumlah,
                            kembali == null ? null : kembali.toLocalDate()
                    ));
                }
            }
        }

        return hasil;
    }

    @Override
    public List<BarisBukuDipinjam> laporanBuku(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT b.judul, b.penulis, b.kategori, COUNT(*) "
                + "FROM detail_peminjaman d JOIN peminjaman p ON p.id_peminjaman = d.id_peminjaman "
                + "JOIN eksemplar e ON e.id_eksemplar = d.id_eksemplar JOIN buku b ON b.id_buku = e.id_buku "
                + "WHERE p.tanggal_pinjam BETWEEN ? AND ? "
                + "GROUP BY b.id_buku, b.judul, b.penulis, b.kategori "
                + "ORDER BY COUNT(*) DESC, b.judul";

        List<BarisBukuDipinjam> hasil = new ArrayList<>();

        try (Connection c = KoneksiDb.buka();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new BarisBukuDipinjam(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getInt(4)
                    ));
                }
            }
        }

        return hasil;
    }

}