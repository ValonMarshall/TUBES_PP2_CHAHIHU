package perpustakaan;

import java.util.Objects;

/**
 * Pembantu uji sederhana tanpa library tambahan. Setiap pemeriksaan
 * mencetak LULUS atau GAGAL, lalu {@link #selesai()} keluar dengan kode 1
 * jika ada yang gagal.
 */
public final class Uji {

    private static int lulus;
    private static int gagal;

    private Uji() {
    }

    /** Lulus jika kondisi bernilai true. */
    public static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("LULUS: " + nama);
        } else {
            gagal++;
            System.out.println("GAGAL: " + nama);
        }
    }

    /** Lulus jika harapan sama dengan aktual. */
    public static void sama(String nama, Object harapan, Object aktual) {
        boolean cocok = Objects.equals(harapan, aktual);
        cek(cocok ? nama : nama + " (harapan " + harapan + ", aktual " + aktual + ")", cocok);
    }

    /** Lulus jika aksi melempar exception bertipe yang diharapkan. */
    public static void melempar(String nama, Class<? extends Throwable> tipe, Aksi aksi) {
        try {
            aksi.jalankan();
            cek(nama + " (tidak ada exception)", false);
        } catch (Throwable t) {
            boolean cocok = tipe.isInstance(t);
            cek(cocok ? nama : nama + " (aktual " + t + ")", cocok);
        }
    }

    /** Mencetak rekap dan keluar dengan kode 1 jika ada pemeriksaan yang gagal. */
    public static void selesai() {
        System.out.println("Rekap: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    /** Aksi yang boleh melempar exception apa pun. */
    @FunctionalInterface
    public interface Aksi {
        void jalankan() throws Exception;
    }
}