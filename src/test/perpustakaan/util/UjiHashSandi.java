package test.perpustakaan.util;

import perpustakaan.Uji;

/** Uji hash kata sandi. */
public class UjiHashSandi {

    public static void main(String[] args) {
        String tersimpan = HashSandi.buat("Rahasia1!".toCharArray());

        Uji.cek("kata sandi yang sama cocok", HashSandi.cocok("Rahasia1!".toCharArray(), tersimpan));
        Uji.cek("huruf besar kecil dibedakan", !HashSandi.cocok("rahasia1!".toCharArray(), tersimpan));
        Uji.cek("hash tidak berisi kata sandi asli", !tersimpan.contains("Rahasia1!"));
        Uji.cek("dua hash untuk kata sandi sama berbeda",
                !tersimpan.equals(HashSandi.buat("Rahasia1!".toCharArray())));
        Uji.cek("hash kosong ditolak", !HashSandi.cocok("x".toCharArray(), ""));
        Uji.cek("hash null ditolak", !HashSandi.cocok("x".toCharArray(), null));
        Uji.cek("hash rusak ditolak", !HashSandi.cocok("x".toCharArray(), "abc$def"));
        Uji.cek("hash dengan Base64 rusak ditolak",
                !HashSandi.cocok("x".toCharArray(), "pbkdf2$100000$@@@$@@@"));
        Uji.cek("hash dengan iterasi bukan angka ditolak",
                !HashSandi.cocok("x".toCharArray(), "pbkdf2$abc$AAAA$AAAA"));
        Uji.selesai();
    }
}
