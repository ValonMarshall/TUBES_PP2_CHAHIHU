package perpustakaan;

import java.time.LocalDate;
import javax.swing.SwingUtilities;
import perpustakaan.view.FormLogin;
import perpustakaan.view.Layanan;

/** Titik masuk aplikasi. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin(Layanan.mysql(LocalDate::now)).setVisible(true));
    }
}
