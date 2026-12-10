// Dibantu AI untuk mempercantik JDialog transaksi Check-In penyewaan kamar
package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Penghuni;
import model.UnitKamar;

public class DialogSewaKamar extends JDialog {
    private final JComboBox<Penghuni> pilihPenghuni = new JComboBox<>();
    private final JComboBox<UnitKamar> pilihKamar = new JComboBox<>();
    private final JSpinner pilihDurasi = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));
    private final JTextField isiDeposit = new JTextField("250000", 12);
    private final JLabel labelEstimasi = new JLabel("Rp 0");

    private boolean disetujui = false;

    public DialogSewaKamar(JFrame induk, List<Penghuni> daftarPenghuni, List<UnitKamar> daftarKamarLayak) {
        super(induk, "Transaksi Check-In — Sewa Unit Kamar", true);
        for (Penghuni p : daftarPenghuni) pilihPenghuni.addItem(p);
        for (UnitKamar k : daftarKamarLayak) pilihKamar.addItem(k);
        aturRendererDropdown();
        susunTampilan();
        hitungEstimasi();
        pack();
        setLocationRelativeTo(induk);
    }

    private void aturRendererDropdown() {
        pilihPenghuni.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Penghuni p) {
                    setText(p.getNamaLengkap() + " — NIK: " + p.getNik());
                }
                return this;
            }
        });

        pilihKamar.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof UnitKamar k) {
                    setText(String.format("%s (%s) — Rp %,.0f/bln",
                            k.getNomorKamar(), k.tipeKamar(), k.hitungTotalBiayaBulanan()));
                }
                return this;
            }
        });
    }

    private void susunTampilan() {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 20, 14, 20));

        labelEstimasi.setFont(GayaUI.font(Font.BOLD, 16f));
        labelEstimasi.setForeground(GayaUI.HIJAU_UTAMA);

        form.add(new JLabel("Pilih Penghuni"));          form.add(pilihPenghuni);
        form.add(new JLabel("Pilih Unit Kamar"));        form.add(pilihKamar);
        form.add(new JLabel("Durasi Sewa (Bulan)"));     form.add(pilihDurasi);
        form.add(new JLabel("Biaya Deposit (Rp)"));      form.add(isiDeposit);
        form.add(new JLabel("Estimasi Total Tagihan"));  form.add(labelEstimasi);

        pilihKamar.addActionListener(e -> hitungEstimasi());
        pilihDurasi.addChangeListener(e -> hitungEstimasi());
        isiDeposit.addActionListener(e -> hitungEstimasi());

        JButton btnBatal = GayaUI.buatTombol("Batal", GayaUI.GayaTombol.NETRAL, "");
        JButton btnProses = GayaUI.buatTombol("Proses Check-In", GayaUI.GayaTombol.PRIMER, "✓");
        btnBatal.addActionListener(e -> dispose());
        btnProses.addActionListener(e -> konfirmasi());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        panelTombol.setBackground(GayaUI.LATAR_UTAMA);
        panelTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GayaUI.GARIS_HALUS));
        panelTombol.add(btnBatal);
        panelTombol.add(btnProses);

        setLayout(new BorderLayout());
        add(GayaUI.buatHeaderDialog(
                "Transaksi Check-In Kamar Baru",
                "Status unit kamar terpilih otomatis berubah menjadi TERISI setelah disimpan"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void hitungEstimasi() {
        UnitKamar k = (UnitKamar) pilihKamar.getSelectedItem();
        if (k == null) return;
        try {
            int bulan = (Integer) pilihDurasi.getValue();
            double deposit = Double.parseDouble(isiDeposit.getText().trim());
            double total = (k.hitungTotalBiayaBulanan() * bulan) + deposit;
            labelEstimasi.setText(String.format("Rp %,.0f", total));
        } catch (NumberFormatException ignored) {
            labelEstimasi.setText("Format deposit tidak valid");
        }
    }

    private void konfirmasi() {
        disetujui = true;
        dispose();
    }

    public boolean isDisetujui() { return disetujui; }
    public Penghuni getPenghuniTerpilih() { return (Penghuni) pilihPenghuni.getSelectedItem(); }
    public UnitKamar getKamarTerpilih() { return (UnitKamar) pilihKamar.getSelectedItem(); }
    public int getDurasiBulan() { return (Integer) pilihDurasi.getValue(); }
    public double getBiayaDeposit() throws NumberFormatException {
        return Double.parseDouble(isiDeposit.getText().trim());
    }
}
