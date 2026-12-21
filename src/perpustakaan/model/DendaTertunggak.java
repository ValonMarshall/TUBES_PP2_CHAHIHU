package perpustakaan.model;


/**
 * Satu baris di daftar denda. Ada dua macam: denda tercatat yang belum lunas,
 * dan denda berjalan untuk buku yang lewat jatuh tempo tetapi belum
 * dikembalikan ({@code berjalan} true, idDenda 0). Denda berjalan terus naik
 * setiap hari dan baru tercatat saat bukunya dikembalikan.
 * hariTerlambat null untuk denda buku hilang.
 */
public record DendaTertunggak(int idDenda, int idAnggota, String noInduk, String namaAnggota,
        JenisAnggota jenisAnggota, String judul, JenisDenda jenis, Integer hariTerlambat, int jumlah,
        boolean berjalan) {
}
