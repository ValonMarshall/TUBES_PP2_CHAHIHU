package perpustakaan.view;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import perpustakaan.util.Format;

/**
 * TableModel untuk satu jenis data (Modul 10). Setiap kolom punya nama, tipe
 * nilai yang sebenarnya, dan cara mengambil nilainya dari objek baris.
 * Baris dibaca lewat {@link #getBaris(int)} setelah indeks tampilan diubah
 * dengan {@code convertRowIndexToModel}.
 */
public class ModelTabel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    /** Definisi satu kolom. */
    public record Kolom<T>(String nama, Class<?> tipe, Function<T, ?> nilai) {
    }

    private final transient List<Kolom<T>> kolom;
    private transient List<T> data = List.of();

    public ModelTabel(List<Kolom<T>> kolom) {
        this.kolom = List.copyOf(kolom);
    }

    public static <T, V> Kolom<T> kolom(String nama, Class<V> tipe, Function<T, V> nilai) {
        return new Kolom<>(nama, tipe, nilai);
    }

    /**
     * Kolom bertipe LocalDate ditampilkan dengan format dd-MM-yyyy, sama seperti
     * isian tanggal. Kolom ID dan Tahun diletakkan di tengah sel.
     */
    public static void rapikan(JTable tabel) {
        tabel.setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object nilai) {
                setText(nilai == null ? "" : Format.tanggal((LocalDate) nilai));
            }
        });
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer uang = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object nilai) {
                setText(nilai == null ? "" : Format.ribuan(nilai.toString()));
            }
        };
        uang.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k = 0; k < tabel.getColumnCount(); k++) {
            String nama = tabel.getColumnName(k);
            if (nama.equals("ID") || nama.startsWith("Tahun")) {
                tabel.getColumnModel().getColumn(k).setCellRenderer(tengah);
            } else if (nama.endsWith("(Rp)")) {
                tabel.getColumnModel().getColumn(k).setCellRenderer(uang);
            }
        }
    }

    public void setData(List<T> dataBaru) {
        data = List.copyOf(dataBaru);
        fireTableDataChanged();
    }

    public List<T> getData() {
        return data;
    }

    public T getBaris(int barisModel) {
        return data.get(barisModel);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.size();
    }

    @Override
    public String getColumnName(int k) {
        return kolom.get(k).nama();
    }

    @Override
    public Class<?> getColumnClass(int k) {
        return kolom.get(k).tipe();
    }

    @Override
    public Object getValueAt(int baris, int k) {
        return kolom.get(k).nilai().apply(data.get(baris));
    }
}
