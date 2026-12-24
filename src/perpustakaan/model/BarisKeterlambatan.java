package perpustakaan.model;


import java.time.LocalDate;


/**
 * Satu baris laporan keterlambatan. kelas null untuk guru, tanggalKembali null
 * jika buku belum kembali.
 */
public record BarisKeterlambatan(String kelas, String noInduk, String namaAnggota, JenisAnggota jenis, String judul,
        LocalDate tanggalJatuhTempo, LocalDate tanggalKembali, int hariTerlambat, int dendaTerlambat) {
}
