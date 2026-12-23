package perpustakaan.service;

import java.util.regex.Pattern;

/** Pemeriksaan isian yang dipakai beberapa service (F4). */
final class Validasi {

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}");

    private Validasi() {
    }

    /** Isian wajib: tidak boleh kosong dan tidak boleh melebihi panjang kolom. Mengembalikan isian tanpa spasi tepi. */
    static String wajib(String isian, String label, int panjangMaks) throws ValidasiException {
        String bersih = isian == null ? "" : isian.trim();
        if (bersih.isEmpty()) {
            throw new ValidasiException(label + " wajib diisi.");
        }
        if (bersih.length() > panjangMaks) {
            throw new ValidasiException(label + " paling banyak " + panjangMaks + " karakter.");
        }
        return bersih;
    }

    /** Isian boleh kosong. Kosong dikembalikan sebagai null. */
    static String boleh(String isian, String label, int panjangMaks) throws ValidasiException {
        String bersih = isian == null ? "" : isian.trim();
        return bersih.isEmpty() ? null : wajib(bersih, label, panjangMaks);
    }

    /** Email boleh kosong. Jika diisi, formatnya harus benar. */
    static String email(String isian) throws ValidasiException {
        String bersih = boleh(isian, "Email", 100);
        if (bersih != null && !EMAIL.matcher(bersih).matches()) {
            throw new ValidasiException("Format email salah, contoh: nama@sekolah.sch.id.");
        }
        return bersih;
    }
}
