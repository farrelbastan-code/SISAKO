// Dibantu AI untuk mempercantik JDialog modal unit kamar dengan header gradasi dan tombol modern
package gui;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.*;

public class DialogKamar extends JDialog {
    private final JTextField isiKode = new JTextField(14);
    private final JTextField isiNomor = new JTextField(14);
    private final JTextField isiLantai = new JTextField(6);
    private final JComboBox<String> pilihTipe = new JComboBox<>(new String[]{"Reguler", "AC", "VIP"});
    private final JTextField isiTarif = new JTextField(14);
    private final JComboBox<StatusKamar> pilihStatus = new JComboBox<>(StatusKamar.values());
    private final JTextField isiAtribut1 = new JTextField(12);
    private final JTextField isiAtribut2 = new JTextField(12);
    private final JLabel labelAtribut1 = new JLabel("Kapasitas (orang)");
    private final JLabel labelAtribut2 = new JLabel("Sisa Token (kWh)");

    private transient UnitKamar hasil;

    public DialogKamar(JFrame induk, UnitKamar dataAwal) {
        super(induk, dataAwal == null ? "Tambah Unit Kamar Baru" : "Ubah Data Unit Kamar", true);
        susunTampilan(dataAwal == null);
        if (dataAwal != null) {
            isiDataAwal(dataAwal);
        }
        pack();
        setLocationRelativeTo(induk);
    }

    private void susunTampilan(boolean modeBaru) {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 20, 14, 20));

        form.add(new JLabel("Kode Kamar (cth: KMR-103)")); form.add(isiKode);
        form.add(new JLabel("Nomor Kamar (cth: A-03)"));   form.add(isiNomor);
        form.add(new JLabel("Lantai (1-10)"));             form.add(isiLantai);
        form.add(new JLabel("Tipe Kamar"));                form.add(pilihTipe);
        form.add(new JLabel("Tarif Bulanan (Rp)"));        form.add(isiTarif);
        form.add(new JLabel("Status Kamar"));              form.add(pilihStatus);
        form.add(labelAtribut1);                           form.add(isiAtribut1);
        form.add(labelAtribut2);                           form.add(isiAtribut2);

        pilihTipe.addActionListener(e -> perbaruiLabelKhusus());

        JButton btnBatal = GayaUI.buatTombol("Batal", GayaUI.GayaTombol.NETRAL, "");
        JButton btnSimpan = GayaUI.buatTombol("Simpan Data", GayaUI.GayaTombol.PRIMER, "✓");
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> bentukHasil());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        panelTombol.setBackground(GayaUI.LATAR_UTAMA);
        panelTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GayaUI.GARIS_HALUS));
        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        setLayout(new BorderLayout());
        add(GayaUI.buatHeaderDialog(
                modeBaru ? "Tambah Unit Kamar Baru" : "Perbarui Data Unit Kamar",
                "Lengkapi spesifikasi unit kamar dan tarif sewa bulanan"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
        perbaruiLabelKhusus();
    }

    private void perbaruiLabelKhusus() {
        String tipe = (String) pilihTipe.getSelectedItem();
        if ("Reguler".equals(tipe)) {
            labelAtribut1.setText("Kapasitas (orang)");
            labelAtribut2.setText("Token Listrik (Non-Token)");
            isiAtribut2.setText("-");
            isiAtribut2.setEnabled(false);
        } else if ("AC".equals(tipe)) {
            labelAtribut1.setText("Daya AC (PK, cth: 0.5)");
            labelAtribut2.setText("Sisa Token (kWh, min 10)");
            if ("-".equals(isiAtribut2.getText())) isiAtribut2.setText("");
            isiAtribut2.setEnabled(true);
        } else {
            labelAtribut1.setText("Kamar Mandi Dalam (Ya/Tidak)");
            labelAtribut2.setText("Sisa Token (kWh, min 15)");
            if ("-".equals(isiAtribut2.getText())) isiAtribut2.setText("");
            isiAtribut2.setEnabled(true);
        }
    }

    private void isiDataAwal(UnitKamar k) {
        isiKode.setText(k.getKodeKamar());
        isiKode.setEditable(false);
        isiNomor.setText(k.getNomorKamar());
        isiLantai.setText(String.valueOf(k.getLantai()));
        pilihTipe.setSelectedItem(k.tipeKamar());
        pilihTipe.setEnabled(false);
        isiTarif.setText(String.format("%.0f", k.getTarifBulanan()));
        pilihStatus.setSelectedItem(k.getStatusKamar());
        perbaruiLabelKhusus();

        if (k instanceof KamarReguler kr) {
            isiAtribut1.setText(String.valueOf(kr.getKapasitasOrang()));
        } else if (k instanceof KamarAC ka) {
            isiAtribut1.setText(String.valueOf(ka.getDayaPK()));
            isiAtribut2.setText(String.valueOf(ka.getSisaKwh()));
        } else if (k instanceof KamarVIP kv) {
            isiAtribut1.setText(kv.isKamarMandiDalam() ? "Ya" : "Tidak");
            isiAtribut2.setText(String.valueOf(kv.getSisaKwh()));
        }
    }

    private void bentukHasil() {
        try {
            String kode = isiKode.getText().trim().toUpperCase();
            String nomor = isiNomor.getText().trim();
            int lantai = Integer.parseInt(isiLantai.getText().trim());
            double tarif = Double.parseDouble(isiTarif.getText().trim());
            StatusKamar status = (StatusKamar) pilihStatus.getSelectedItem();
            String tipe = (String) pilihTipe.getSelectedItem();

            if ("AC".equals(tipe)) {
                double pk = Double.parseDouble(isiAtribut1.getText().trim());
                double kwh = Double.parseDouble(isiAtribut2.getText().trim());
                hasil = new KamarAC(kode, nomor, lantai, tarif, status, pk, kwh, LocalDate.now());
            } else if ("VIP".equals(tipe)) {
                String teksKm = isiAtribut1.getText().trim();
                boolean kmDalam = teksKm.equalsIgnoreCase("Ya") || teksKm.equalsIgnoreCase("true");
                double kwh = Double.parseDouble(isiAtribut2.getText().trim());
                hasil = new KamarVIP(kode, nomor, lantai, tarif, status, kmDalam, kwh);
            } else {
                int kapasitas = Integer.parseInt(isiAtribut1.getText().trim());
                hasil = new KamarReguler(kode, nomor, lantai, tarif, status, kapasitas, LocalDate.now());
            }
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Pastikan Lantai, Tarif, Kapasitas/Daya PK, dan Sisa kWh diisi dengan angka yang benar.",
                    "Format Angka Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    public UnitKamar getHasil() { return hasil; }
}
