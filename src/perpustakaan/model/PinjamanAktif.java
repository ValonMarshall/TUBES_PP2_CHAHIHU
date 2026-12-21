package perpustakaan.model;

import java.time.LocalDate;

/** Buku yang masih dipinjam, beserta anggota peminjamnya. */
public record PinjamanAktif(int idDetail, int idPeminjaman, int idEksemplar, String kodeEksemplar, String judul,
        int hargaBuku, LocalDate tanggalPinjam, LocalDate tanggalJatuhTempo, String noInduk, String namaAnggota) {
}