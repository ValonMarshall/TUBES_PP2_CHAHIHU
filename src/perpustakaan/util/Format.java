package perpustakaan.util;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


/** Format tampilan tanggal dan uang yang dipakai di form dan laporan. */
public final class Format {


    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");


    private Format() {
    }


    /** Contoh: 05-01-2027. Null menjadi "-". */
    public static String tanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(TANGGAL);
    }


    /** Contoh: Rp1.250.000. */
    public static String rupiah(int jumlah) {
        return String.format(INDONESIA, "Rp%,d", jumlah);
    }


    /** Angka dengan titik ribuan. Contoh: "100000" menjadi "100.000". Isian berupa angka saja. */
    public static String ribuan(String angka) {
        return angka.isEmpty() ? "" : String.format(INDONESIA, "%,d", Long.parseLong(angka));
    }


    /**
     * ISBN dengan tanda hubung per 3 angka, angka terakhir sendiri.
     * Contoh: "9786020000066" menjadi "978-602-000-006-6". Selain angka diabaikan. Null menjadi "".
     */
    public static String isbn(String isian) {
        if (isian == null) {
            return "";
        }
        String angka = isian.replaceAll("\\D", "");
        StringBuilder hasil = new StringBuilder();
        for (int i = 0; i < angka.length(); i++) {
            boolean awalKelompok = i > 0 && (i % 3 == 0 && i < 12 || i == 12);
            if (awalKelompok) {
                hasil.append('-');
            }
            hasil.append(angka.charAt(i));
        }
        return hasil.toString();
    }
}
