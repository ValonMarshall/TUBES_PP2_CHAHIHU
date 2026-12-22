package perpustakaan;


import java.sql.SQLException;


/** Uji schema.sql dan data_uji.sql. Butuh MySQL hidup dan db.properties yang benar. */
public class UjiSkemaDanData {


    public static void main(String[] args) throws Exception {
        DbUji.reset();
        DbUji.reset();
        Uji.cek("impor ulang dua kali berhasil", true);
        Uji.sama("jumlah tabel", 8L, DbUji.nilai(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()"));
        Uji.sama("jumlah foreign key", 9L, DbUji.nilai(
                "SELECT COUNT(*) FROM information_schema.referential_constraints WHERE constraint_schema = DATABASE()"));


        gagal("siswa tanpa kelas", 3819, "INSERT INTO anggota(no_induk,nama,jenis) VALUES('1','A','SISWA')");
        gagal("guru tidak punya kelas", 3819, "INSERT INTO anggota(no_induk,nama,jenis,kelas) VALUES('2','B','GURU','X IPA 1')");
        gagal("harga buku 0", 3819, "INSERT INTO buku(judul,penulis,penerbit,tahun_terbit,kategori,harga) "
                + "VALUES('J','P','T',2020,'Fiksi',0)");
        gagal("no induk ganda", 1062, "INSERT INTO anggota(no_induk,nama,jenis,kelas) VALUES('2024100001','A','SISWA','X IPA 1')");
        gagal("anggota peminjaman tidak ada", 1452, "INSERT INTO peminjaman(id_anggota,id_pengguna,tanggal_pinjam,"
                + "tanggal_jatuh_tempo) VALUES(999,1,CURDATE(),CURDATE())");
        gagal("jatuh tempo sebelum tanggal pinjam", 3819, "INSERT INTO peminjaman(id_anggota,id_pengguna,"
                + "tanggal_pinjam,tanggal_jatuh_tempo) VALUES(1,1,CURDATE(),CURDATE() - INTERVAL 1 DAY)");
        Uji.sama("kelas panjang diterima", 1, DbUji.ubah(
                "INSERT INTO anggota(no_induk,nama,jenis,kelas) VALUES('2024100099','C','SISWA','XII BAHASA 10')"));


        Uji.sama("eksemplar dipinjam", 2L, DbUji.nilai("SELECT COUNT(*) FROM eksemplar WHERE status='DIPINJAM'"));
        Uji.sama("denda belum lunas", 1L, DbUji.nilai("SELECT COUNT(*) FROM denda WHERE tanggal_lunas IS NULL"));
        Uji.sama("anggota ditangguhkan", 1L, DbUji.nilai("SELECT COUNT(*) FROM anggota WHERE status='DITANGGUHKAN'"));
        Uji.sama("buku terlambat belum kembali", 1L, DbUji.nilai(
                "SELECT COUNT(*) FROM detail_peminjaman d JOIN peminjaman p USING(id_peminjaman) "
                + "LEFT JOIN pengembalian k USING(id_detail) WHERE k.id_pengembalian IS NULL "
                + "AND p.tanggal_jatuh_tempo < CURDATE()"));
        Uji.sama("nama dengan petik", "Nur'aini Lestari", DbUji.nilai("SELECT nama FROM anggota WHERE id_anggota=2"));
        DbUji.reset();
        Uji.selesai();
    }


    private static void gagal(String nama, int kode, String sql) {
        try {
            DbUji.ubah(sql);
            Uji.cek(nama + " (diterima, seharusnya ditolak)", false);
        } catch (SQLException e) {
            Uji.sama(nama, kode, e.getErrorCode());
        }
    }
}
