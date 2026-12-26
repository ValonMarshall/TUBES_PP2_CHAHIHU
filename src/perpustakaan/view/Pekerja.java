package perpustakaan.view;

import java.sql.SQLException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingWorker;
import perpustakaan.service.ValidasiException;
import perpustakaan.util.PesanDb;

/**
 * Menjalankan akses database di luar Event Dispatch Thread dengan SwingWorker.
 * Tombol yang diberikan dinonaktifkan selama proses dan selalu diaktifkan lagi.
 */
final class Pekerja {

    /** Pekerjaan yang berjalan di thread latar. */
    @FunctionalInterface
    interface Tugas<T> {
        T jalankan() throws Exception;
    }

    private Pekerja() {
    }

    static <T> void jalankan(JLabel pesan, Tugas<T> tugas, Consumer<T> berhasil, JComponent... kunci) {
        jalankan(pesan, "", tugas, berhasil, kunci);
    }

    /**
     * @param awalanGagal teks di depan pesan gagal, misalnya untuk membedakan
     *     "data tersimpan tetapi daftar gagal dimuat ulang" dari "data gagal disimpan"
     */
    static <T> void jalankan(JLabel pesan, String awalanGagal, Tugas<T> tugas, Consumer<T> berhasil,
            JComponent... kunci) {
        for (JComponent k : kunci) {
            k.setEnabled(false);
        }
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tugas.jalankan();
            }

            @Override
            protected void done() {
                // Popup pesan muncul di bawah tombol yang menjalankan pekerjaan ini.
                pesan.putClientProperty(Ui.JANGKAR, kunci.length > 0 ? kunci[0] : null);
                try {
                    berhasil.accept(get());
                } catch (ExecutionException e) {
                    Ui.gagal(pesan, awalanGagal + pesanDari(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    pesan.putClientProperty(Ui.JANGKAR, null);
                    for (JComponent k : kunci) {
                        k.setEnabled(true);
                    }
                }
            }
        }.execute();
    }

    static String pesanDari(Throwable t) {
        if (t instanceof ValidasiException) {
            return t.getMessage();
        }
        if (t instanceof SQLException e) {
            return PesanDb.terjemahkan(e);
        }
        t.printStackTrace();
        return "Terjadi kesalahan pada aplikasi: " + t.getMessage();
    }
}
