package perpustakaan.util;


import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;


/**
 * Membuat dan memeriksa hash kata sandi dengan PBKDF2 bawaan Java.
 * Format simpanan: {@code pbkdf2$<iterasi>$<salt Base64>$<hash Base64>}.
 */
public final class HashSandi {


    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final int ITERASI = 100_000;
    private static final int PANJANG_SALT = 16;
    private static final int PANJANG_HASH_BIT = 256;
    private static final SecureRandom ACAK = new SecureRandom();


    private HashSandi() {
    }


    /** Membuat hash baru dengan salt acak. */
    public static String buat(char[] sandi) {
        byte[] salt = new byte[PANJANG_SALT];
        ACAK.nextBytes(salt);
        byte[] hash = hitung(sandi, salt, ITERASI);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERASI + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }


    /** Memeriksa kata sandi. Hash tersimpan yang kosong atau rusak selalu menghasilkan false. */
    public static boolean cocok(char[] sandi, String tersimpan) {
        if (sandi == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !bagian[0].equals("pbkdf2")) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] harapan = Base64.getDecoder().decode(bagian[3]);
            if (iterasi < 1 || salt.length == 0 || harapan.length == 0) {
                return false;
            }
            return MessageDigest.isEqual(harapan, hitung(sandi, salt, iterasi));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }


    private static byte[] hitung(char[] sandi, byte[] salt, int iterasi) {
        PBEKeySpec spec = new PBEKeySpec(sandi, salt, iterasi, PANJANG_HASH_BIT);
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia di JDK ini", e);
        } finally {
            spec.clearPassword();
        }
    }


    /** Mencetak hash untuk kata sandi akun uji. Contoh: java -cp bin perpustakaan.util.HashSandi Admin123! */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Pemakaian: java -cp bin perpustakaan.util.HashSandi <kata sandi>");
            return;
        }
        System.out.println(buat(args[0].toCharArray()));
    }
}
