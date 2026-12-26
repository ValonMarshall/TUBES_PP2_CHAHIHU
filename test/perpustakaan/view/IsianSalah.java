package perpustakaan.view;

import javax.swing.JComponent;

/** Isian form tidak lolos pemeriksaan. Menyimpan komponen yang perlu diberi fokus. */
class IsianSalah extends Exception {

    private static final long serialVersionUID = 1L;

    private final transient JComponent komponen;

    IsianSalah(JComponent komponen, String pesan) {
        super(pesan);
        this.komponen = komponen;
    }

    JComponent getKomponen() {
        return komponen;
    }
}
