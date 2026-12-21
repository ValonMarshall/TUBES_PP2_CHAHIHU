package perpustakaan.model;

import java.time.LocalDate;

/**
 * Satu baris laporan peminjaman per periode. tanggalKembali null jika masih ada
 * buku dari transaksi ini yang belum dikembalikan.
 */
public record BarisPeminjaman(int idPeminjaman, LocalDate tanggalPinjam, String noInduk, String namaAnggota,
        JenisAnggota jenis, int jumlahBuku, LocalDate tanggalKembali) {
}