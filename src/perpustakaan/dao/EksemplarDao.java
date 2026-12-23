package perpustakaan.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import perpustakaan.model.Eksemplar;
import perpustakaan.model.StatusEksemplar;

/** Akses data salinan fisik buku. */
public interface EksemplarDao {

    /** Menyimpan eksemplar baru dan mengembalikan id barunya. */
    int simpan(Eksemplar eksemplar) throws SQLException;

    /** Menyimpan status baru. Perpindahan status diperiksa dulu lewat model {@code Eksemplar}. */
    void ubahStatus(int idEksemplar, StatusEksemplar status) throws SQLException;

    /** True jika kode sudah dipakai eksemplar lain selain {@code kecualiId}. */
    boolean adaKode(String kodeEksemplar, int kecualiId) throws SQLException;

    /** Mencari semua eksemplar berdasarkan ID buku. */
    List<Eksemplar> cariPerBuku(int idBuku) throws SQLException;

    Optional<Eksemplar> cariId(int idEksemplar) throws SQLException;

    /** Mencari eksemplar berdasarkan kode eksemplar. */
    Optional<Eksemplar> cariKode(String kodeEksemplar) throws SQLException;
}