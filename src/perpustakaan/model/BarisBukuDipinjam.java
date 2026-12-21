package perpustakaan.model;

/** Satu baris laporan buku yang dipinjam: berapa kali satu judul dipinjam dalam periode. */
public record BarisBukuDipinjam(String judul, String penulis, String kategori, int jumlahDipinjam) {
}