// Dibantu AI untuk membuat AbstractTableModel daftar transaksi kontrak sewa dan simulasi denda aktif
package gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import pola.DendaHarianTetap;
import pola.SkemaDendaKost;
import transaksi.KontrakSewa;
import transaksi.RincianTagihan;

public class ModelTabelKontrak extends AbstractTableModel {
    private static final String[] KOLOM = {
        "No. Kontrak", "Nama Penghuni", "Unit Kamar", "Tgl Mulai", "Jatuh Tempo",
        "Total Tagihan", "Denda / Estimasi", "Status Kontrak"
    };
    private transient List<KontrakSewa> data = new ArrayList<>();
    private transient SkemaDendaKost skemaAktif = new DendaHarianTetap();

    public void muat(List<KontrakSewa> daftarBaru) {
        this.data = new ArrayList<>(daftarBaru);
        fireTableDataChanged();
    }

    public void aturSkemaDenda(SkemaDendaKost skema) {
        if (skema != null) {
            this.skemaAktif = skema;
            fireTableDataChanged();
        }
    }

    public KontrakSewa barisKe(int baris) {
        return (baris >= 0 && baris < data.size()) ? data.get(baris) : null;
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return KOLOM.length; }
    @Override public String getColumnName(int col) { return KOLOM[col]; }

    @Override
    public Object getValueAt(int baris, int kolom) {
        KontrakSewa k = data.get(baris);
        String infoKamar = "-";
        if (!k.getDaftarRincian().isEmpty()) {
            RincianTagihan r = k.getDaftarRincian().get(0);
            infoKamar = r.getKamar().getNomorKamar() + " (" + r.getKamar().tipeKamar() + ")";
        }

        double nominalDenda = k.sudahSelesai() ? k.getDendaDibayar() : k.hitungDenda(skemaAktif);
        String statusTeks;
        if (k.sudahSelesai()) {
            statusTeks = "Selesai (" + k.getTanggalSelesai() + ")";
        } else if (k.terlambat()) {
            statusTeks = "Terlambat " + k.hitungHariTerlambat() + " hr";
        } else {
            statusTeks = "Aktif";
        }

        return switch (kolom) {
            case 0 -> k.getNomorKontrak();
            case 1 -> k.getPenghuni().getNamaLengkap();
            case 2 -> infoKamar;
            case 3 -> k.getTanggalMulai().toString();
            case 4 -> k.getTanggalJatuhTempo().toString();
            case 5 -> String.format("Rp %,.0f", k.totalTagihan());
            case 6 -> String.format("Rp %,.0f", nominalDenda);
            case 7 -> statusTeks;
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
