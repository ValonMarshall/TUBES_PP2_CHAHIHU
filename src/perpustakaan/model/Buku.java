package perpustakaan.model;


import java.util.List;


/** Data judul buku. Salinan fisiknya disimpan sebagai {@link Eksemplar}. */
public class Buku {


    /** Pilihan kategori di form buku. */
    public static final List<String> KATEGORI = List.of("Pelajaran", "Fiksi", "Nonfiksi", "Referensi");


    private int idBuku;
    private String isbn;
    private String judul;
    private String penulis;
    private String penerbit;
    private int tahunTerbit;
    private String kategori;
    private int harga;


    public Buku(int idBuku, String isbn, String judul, String penulis, String penerbit, int tahunTerbit,
            String kategori, int harga) {
        this.idBuku = idBuku;
        this.isbn = isbn;
        this.judul = judul;
        this.penulis = penulis;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.kategori = kategori;
        this.harga = harga;
    }


    public int getIdBuku() {
        return idBuku;
    }


    public void setIdBuku(int idBuku) {
        this.idBuku = idBuku;
    }


    /** ISBN boleh null untuk buku lama atau terbitan sekolah. */
    public String getIsbn() {
        return isbn;
    }


    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }


    public String getJudul() {
        return judul;
    }


    public void setJudul(String judul) {
        this.judul = judul;
    }


    public String getPenulis() {
        return penulis;
    }


    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }


    public String getPenerbit() {
        return penerbit;
    }


    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }


    public int getTahunTerbit() {
        return tahunTerbit;
    }


    public void setTahunTerbit(int tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }


    public String getKategori() {
        return kategori;
    }


    public void setKategori(String kategori) {
        this.kategori = kategori;
    }


    /** Harga dalam rupiah, dipakai untuk ganti rugi buku hilang. */
    public int getHarga() {
        return harga;
    }


    public void setHarga(int harga) {
        this.harga = harga;
    }
}
