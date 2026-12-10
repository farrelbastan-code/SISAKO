// Dibantu AI untuk membuat AbstractTableModel daftar unit kamar kost
package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import model.*;

public class ModelTabelKamar extends AbstractTableModel {
    private static final String[] KOLOM = {
        "Kode", "Nomor", "Lantai", "Tipe", "Tarif Dasar", "Total Biaya/Bln", "Info Fasilitas", "Status", "Layak Huni"
    };
    private transient List<UnitKamar> data = new ArrayList<>();

    public void muat(List<UnitKamar> daftarBaru) {
        this.data = new ArrayList<>(daftarBaru);
        fireTableDataChanged();
    }

    public UnitKamar barisKe(int baris) {
        return (baris >= 0 && baris < data.size()) ? data.get(baris) : null;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int col) { return KOLOM[col]; }

    @Override
    public Object getValueAt(int baris, int kolom) {
        UnitKamar k = data.get(baris);
        return switch (kolom) {
            case 0 -> k.getKodeKamar();
            case 1 -> k.getNomorKamar();
            case 2 -> "Lantai " + k.getLantai();
            case 3 -> k.tipeKamar();
            case 4 -> String.format("Rp %,.0f", k.getTarifBulanan());
            case 5 -> String.format("Rp %,.0f", k.hitungTotalBiayaBulanan());
            case 6 -> infoFasilitas(k);
            case 7 -> k.getStatusKamar().getLabel();
            case 8 -> k.layakHuni() ? "Siap Huni" : "Belum Siap";
            default -> "";
        };
    }

    private String infoFasilitas(UnitKamar k) {
        if (k instanceof KamarReguler kr) {
            return "Kapasitas " + kr.getKapasitasOrang() + " org";
        } else if (k instanceof KamarAC ka) {
            return String.format("AC %.1f PK | Token %.1f kWh", ka.getDayaPK(), ka.getSisaKwh());
        } else if (k instanceof KamarVIP kv) {
            return String.format("%s | Token %.1f kWh",
                    kv.isKamarMandiDalam() ? "KM Dalam" : "KM Luar", kv.getSisaKwh());
        }
        return "-";
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
