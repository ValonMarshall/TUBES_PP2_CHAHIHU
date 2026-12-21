package perpustakaan.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Satu transaksi peminjaman beserta daftar bukunya. */
public class Peminjaman {

    private int idPeminjaman;
    private final int idAnggota;
    private final int idPengguna;
    private final LocalDate tanggalPinjam;
    private final LocalDate tanggalJatuhTempo;
    private final List<DetailPeminjaman> detail;

    public Peminjaman(int idPeminjaman, int idAnggota, int idPengguna, LocalDate tanggalPinjam,
            LocalDate tanggalJatuhTempo, List<DetailPeminjaman> detail) {
        Objects.requireNonNull(tanggalPinjam, "tanggalPinjam");
        Objects.requireNonNull(tanggalJatuhTempo, "tanggalJatuhTempo");
        if (tanggalJatuhTempo.isBefore(tanggalPinjam)) {
            throw new IllegalArgumentException("Jatuh tempo tidak boleh sebelum tanggal pinjam");
        }
        this.idPeminjaman = idPeminjaman;
        this.idAnggota = idAnggota;
        this.idPengguna = idPengguna;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.detail = List.copyOf(detail);
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(int idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getIdAnggota() {
        return idAnggota;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    /** Daftar buku yang dipinjam, tidak bisa diubah. */
    public List<DetailPeminjaman> getDetail() {
        return detail;
    }
}