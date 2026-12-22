package perpustakaan.report;

import javax.swing.table.TableModel;

/** Data satu laporan yang siap dipratinjau dan dicetak. */
public interface Laporan {

    String getJudul();

    /** Parameter laporan, misalnya periode atau kelas. */
    String getParameter();

    TableModel getModel();

    /** Baris total di bawah tabel. */
    String getRingkasan();
}