// Dibantu AI untuk merender status tabel sebagai pill badge modern dengan zebra striping
package gui;

import java.awt.*;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

public class StatusCellRenderer extends DefaultTableCellRenderer {
    private Color warnaPillLatar = new Color(226, 232, 240);
    private Color warnaPillTeks = new Color(51, 65, 85);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JLabel sel = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);
        sel.setHorizontalAlignment(SwingConstants.CENTER);
        sel.setFont(GayaUI.font(Font.BOLD, 12f));

        if (isSelected) {
            sel.setBackground(new Color(219, 234, 254));
        } else {
            sel.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
        }

        if (value != null) {
            String teks = value.toString();
            if (teks.equalsIgnoreCase("Tersedia") || teks.equalsIgnoreCase("Siap Huni")
                    || teks.equalsIgnoreCase("Aktif")) {
                warnaPillLatar = new Color(220, 252, 231);
                warnaPillTeks = new Color(21, 128, 61);
                sel.setText("● " + teks);
            } else if (teks.equalsIgnoreCase("Terisi") || teks.equalsIgnoreCase("Belum Siap")
                    || teks.startsWith("Terlambat")) {
                warnaPillLatar = new Color(254, 226, 226);
                warnaPillTeks = new Color(185, 28, 28);
                sel.setText("● " + teks);
            } else if (teks.equalsIgnoreCase("Perbaikan")) {
                warnaPillLatar = new Color(254, 243, 199);
                warnaPillTeks = new Color(180, 83, 9);
                sel.setText("● " + teks);
            } else if (teks.startsWith("Selesai")) {
                warnaPillLatar = new Color(226, 232, 240);
                warnaPillTeks = new Color(71, 85, 105);
            } else {
                warnaPillLatar = new Color(241, 245, 249);
                warnaPillTeks = new Color(51, 65, 85);
            }
        }
        sel.setForeground(warnaPillTeks);
        return sel;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Latar sel dasar
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Kapsul pill badge di tengah sel
        int marginX = 10;
        int marginY = 5;
        int lebarPill = Math.max(40, getWidth() - (marginX * 2));
        int tinggiPill = Math.max(18, getHeight() - (marginY * 2));
        g2.setColor(warnaPillLatar);
        g2.fillRoundRect(marginX, marginY, lebarPill, tinggiPill, 16, 16);
        g2.dispose();

        setOpaque(false);
        super.paintComponent(g);
        setOpaque(true);
    }
}
