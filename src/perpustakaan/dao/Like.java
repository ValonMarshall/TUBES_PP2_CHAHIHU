package perpustakaan.dao;


/** Membentuk pola LIKE yang aman. Dipakai bersama {@code LIKE ? ESCAPE '!'}. */
final class Like {


    private Like() {
    }


    /** Kata kunci dicari di bagian mana pun. Tanda %, _, dan ! dianggap huruf biasa. */
    static String mengandung(String kataKunci) {
        String bersih = kataKunci == null ? "" : kataKunci.trim();
        return "%" + bersih.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
