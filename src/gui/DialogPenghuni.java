// Dibantu AI untuk mempercantik JDialog modal data penghuni kost
package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Penghuni;

public class DialogPenghuni extends JDialog {
    private final JTextField isiNik = new JTextField(18);
    private final JTextField isiNama = new JTextField(20);
    private final JTextField isiTelepon = new JTextField(16);
    private final JTextField isiPekerjaan = new JTextField(18);
    private transient Penghuni hasil;

    public DialogPenghuni(JFrame induk, Penghuni dataAwal) {
        super(induk, dataAwal == null ? "Tambah Data Penghuni Baru" : "Ubah Data Penghuni", true);
        susunTampilan(dataAwal == null);
        if (dataAwal != null) {
            isiNik.setText(dataAwal.getNik());
            isiNik.setEditable(false);
            isiNama.setText(dataAwal.getNamaLengkap());
            isiTelepon.setText(dataAwal.getNoTelepon());
            isiPekerjaan.setText(dataAwal.getPekerjaan());
        }
        pack();
        setLocationRelativeTo(induk);
    }

    private void susunTampilan(boolean modeBaru) {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(18, 20, 14, 20));

        form.add(new JLabel("NIK (16 Digit Angka)")); form.add(isiNik);
        form.add(new JLabel("Nama Lengkap"));         form.add(isiNama);
        form.add(new JLabel("Nomor Telepon"));        form.add(isiTelepon);
        form.add(new JLabel("Pekerjaan / Kampus"));   form.add(isiPekerjaan);

        JButton btnBatal = GayaUI.buatTombol("Batal", GayaUI.GayaTombol.NETRAL, "");
        JButton btnSimpan = GayaUI.buatTombol("Simpan Penghuni", GayaUI.GayaTombol.PRIMER, "✓");
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanForm());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        panelTombol.setBackground(GayaUI.LATAR_UTAMA);
        panelTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GayaUI.GARIS_HALUS));
        panelTombol.add(btnBatal);
        panelTombol.add(btnSimpan);

        setLayout(new BorderLayout());
        add(GayaUI.buatHeaderDialog(
                modeBaru ? "Registrasi Penghuni Baru" : "Perbarui Identitas Penghuni",
                "Pastikan NIK 16 digit dan nomor kontak aktif terisi dengan benar"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void simpanForm() {
        hasil = new Penghuni(
                isiNik.getText().trim(),
                isiNama.getText().trim(),
                isiTelepon.getText().trim(),
                isiPekerjaan.getText().trim()
        );
        dispose();
    }

    public Penghuni getHasil() { return hasil; }
}
