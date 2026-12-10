// Dibantu AI untuk membuat AbstractTableModel daftar penghuni kost
package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.Penghuni;

public class ModelTabelPenghuni extends AbstractTableModel {
    private static final String[] KOLOM = {
        "NIK (16 Digit)", "Nama Lengkap", "Nomor Telepon", "Pekerjaan / Status"
    };
    private transient List<Penghuni> data = new ArrayList<>();

    public void muat(List<Penghuni> daftarBaru) {
        this.data = new ArrayList<>(daftarBaru);
        fireTableDataChanged();
    }

    public Penghuni barisKe(int baris) {
        return (baris >= 0 && baris < data.size()) ? data.get(baris) : null;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int col) { return KOLOM[col]; }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Penghuni p = data.get(baris);
        return switch (kolom) {
            case 0 -> p.getNik();
            case 1 -> p.getNamaLengkap();
            case 2 -> p.getNoTelepon();
            case 3 -> p.getPekerjaan();
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
