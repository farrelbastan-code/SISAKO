// Dibantu AI untuk membangun komponen visual modern v1.5 berbasis Graphics2D pada antarmuka Swing SISAKO
package gui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class GayaUI {
    public static final Color LATAR_UTAMA = new Color(241, 245, 249);
    public static final Color KARTU_PUTIH = Color.WHITE;
    public static final Color GARIS_HALUS = new Color(226, 232, 240);
    public static final Color TEKS_UTAMA = new Color(15, 23, 42);
    public static final Color TEKS_SEKUNDER = new Color(100, 116, 139);

    public static final Color BIRU_UTAMA = new Color(37, 99, 235);
    public static final Color BIRU_HOVER = new Color(29, 78, 216);
    public static final Color HIJAU_UTAMA = new Color(5, 150, 105);
    public static final Color HIJAU_HOVER = new Color(4, 120, 87);
    public static final Color MERAH_LATAR = new Color(254, 242, 242);
    public static final Color MERAH_HOVER = new Color(254, 226, 226);
    public static final Color MERAH_TEKS = new Color(185, 28, 28);
    public static final Color NETRAL_LATAR = new Color(248, 250, 252);
    public static final Color NETRAL_HOVER = new Color(241, 245, 249);

    public enum GayaTombol {
        PRIMER, SUKSES, BAHAYA, NETRAL
    }

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, Math.round(size));
    }

    public static void terapkanTemaGlobal() {
        UIManager.put("TabbedPane.font", font(Font.BOLD, 13f));
        UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13f));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12f));
        UIManager.put("Label.font", font(Font.PLAIN, 13f));
    }

    /**
     * Membuat banner header atas bergradien Navy dengan ikon gedung kost yang bersih.
     */
    public static JPanel buatHeaderBanner(String judul, String subjudul) {
        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(15, 23, 42),
                        getWidth(), getHeight(), new Color(30, 58, 138));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        banner.setBorder(new EmptyBorder(14, 20, 14, 20));

        JComponent logoGedung = new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(44, 44); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(59, 130, 246, 65));
                g2.fillRoundRect(0, 0, 44, 44, 12, 12);
                g2.setColor(new Color(96, 165, 250));
                g2.drawRoundRect(0, 0, 43, 43, 12, 12);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(12, 10, 20, 25, 3, 3);
                g2.setColor(new Color(30, 58, 138));
                g2.fillRect(15, 14, 4, 4);
                g2.fillRect(24, 14, 4, 4);
                g2.fillRect(15, 21, 4, 4);
                g2.fillRect(24, 21, 4, 4);
                g2.fillRect(20, 28, 4, 7);
                g2.dispose();
            }
        };

        JPanel teksPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        teksPanel.setOpaque(false);

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(font(Font.BOLD, 18f));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(font(Font.PLAIN, 12f));
        lblSub.setForeground(new Color(191, 219, 254));

        teksPanel.add(lblJudul);
        teksPanel.add(lblSub);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        kiri.add(logoGedung);
        kiri.add(teksPanel);

        banner.add(kiri, BorderLayout.WEST);
        return banner;
    }

    /**
     * Membuat kartu statistik KPI membulat dengan garis aksen kiri dan ikon melingkar.
     */
    public static JPanel buatKartuKPI(String judul, JLabel labelNilai, String keterangan,
                                      Color warnaAksen, Color warnaLatarIkon, String jenisIkon) {
        JPanel kartu = new JPanel(new BorderLayout(10, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape bentuk = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(KARTU_PUTIH);
                g2.fill(bentuk);

                g2.setClip(bentuk);
                g2.setColor(warnaAksen);
                g2.fillRect(0, 0, 5, getHeight());
                g2.setClip(null);

                g2.setColor(GARIS_HALUS);
                g2.draw(bentuk);
                g2.dispose();
            }
        };
        kartu.setOpaque(false);
        kartu.setBorder(new EmptyBorder(12, 16, 12, 14));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(font(Font.BOLD, 11f));
        lblJudul.setForeground(TEKS_SEKUNDER);

        labelNilai.setFont(font(Font.BOLD, 22f));
        labelNilai.setForeground(TEKS_UTAMA);

        JLabel lblKet = new JLabel(keterangan);
        lblKet.setFont(font(Font.PLAIN, 11.5f));
        lblKet.setForeground(warnaAksen);

        JPanel isiTeks = new JPanel(new GridLayout(3, 1, 0, 2));
        isiTeks.setOpaque(false);
        isiTeks.add(lblJudul);
        isiTeks.add(labelNilai);
        isiTeks.add(lblKet);

        JComponent lencanaIkon = buatIkonKPI(warnaAksen, warnaLatarIkon, jenisIkon);
        JPanel wadahIkon = new JPanel(new BorderLayout());
        wadahIkon.setOpaque(false);
        wadahIkon.add(lencanaIkon, BorderLayout.NORTH);

        kartu.add(isiTeks, BorderLayout.CENTER);
        kartu.add(wadahIkon, BorderLayout.EAST);
        return kartu;
    }

    private static JComponent buatIkonKPI(Color warna, Color latar, String tipe) {
        return new JComponent() {
            @Override
            public Dimension getPreferredSize() { return new Dimension(36, 36); }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(latar);
                g2.fillOval(0, 0, 36, 36);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (tipe) {
                    case "TOTAL" -> {
                        g2.drawRect(11, 10, 14, 16);
                        g2.drawLine(15, 14, 15, 14);
                        g2.drawLine(21, 14, 21, 14);
                        g2.drawLine(15, 19, 15, 19);
                        g2.drawLine(21, 19, 21, 19);
                    }
                    case "TERSEDIA" -> {
                        g2.drawLine(11, 18, 16, 23);
                        g2.drawLine(16, 23, 25, 13);
                    }
                    case "TERISI" -> {
                        g2.drawOval(14, 10, 8, 8);
                        g2.drawArc(10, 20, 16, 10, 0, 180);
                    }
                    default -> {
                        g2.setFont(font(Font.BOLD, 13f));
                        g2.drawString("Rp", 10, 23);
                    }
                }
                g2.dispose();
            }
        };
    }

    /**
     * Membuat panel kartu putih membulat sebagai pembungkus isi tab.
     */
    public static JPanel buatWadahKartu() {
        JPanel panel = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KARTU_PUTIH);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(GARIS_HALUS);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));
        return panel;
    }

    /**
     * Membuat tombol modern dengan sudut membulat, warna sesuai fungsi, ikon vektor tajam, dan efek hover.
     */
    public static JButton buatTombol(String teks, GayaTombol gaya, String jenisIkon) {
        JButton btn = new JButton(teks) {
            private boolean sedangHover = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { sedangHover = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { sedangHover = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color latar = switch (gaya) {
                    case PRIMER -> sedangHover ? BIRU_HOVER : BIRU_UTAMA;
                    case SUKSES -> sedangHover ? HIJAU_HOVER : HIJAU_UTAMA;
                    case BAHAYA -> sedangHover ? MERAH_HOVER : MERAH_LATAR;
                    case NETRAL -> sedangHover ? NETRAL_HOVER : NETRAL_LATAR;
                };

                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                if (gaya == GayaTombol.NETRAL) {
                    g2.setColor(new Color(203, 213, 225));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                } else if (gaya == GayaTombol.BAHAYA) {
                    g2.setColor(new Color(254, 202, 202));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        Color warnaTeks = switch (gaya) {
            case PRIMER, SUKSES -> Color.WHITE;
            case BAHAYA -> MERAH_TEKS;
            case NETRAL -> TEKS_UTAMA;
        };

        btn.setFont(font(Font.BOLD, 12.5f));
        btn.setForeground(warnaTeks);
        if (jenisIkon != null && !jenisIkon.isBlank()) {
            btn.setIcon(buatIkonTombol(jenisIkon, warnaTeks));
            btn.setIconTextGap(7);
        }
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 13, 7, 13));
        return btn;
    }

    private static Icon buatIkonTombol(String jenis, Color warna) {
        return new Icon() {
            @Override public int getIconWidth() { return 14; }
            @Override public int getIconHeight() { return 14; }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (jenis) {
                    case "CARI" -> {
                        g2.drawOval(2, 2, 7, 7);
                        g2.drawLine(8, 8, 12, 12);
                    }
                    case "TAMBAH", "+" -> {
                        g2.drawLine(7, 2, 7, 12);
                        g2.drawLine(2, 7, 12, 7);
                    }
                    case "UBAH" -> {
                        g2.drawLine(3, 11, 10, 4);
                        g2.drawLine(8, 3, 11, 6);
                        g2.drawLine(2, 12, 5, 11);
                    }
                    case "HAPUS", "✕" -> {
                        g2.drawLine(3, 3, 11, 11);
                        g2.drawLine(11, 3, 3, 11);
                    }
                    case "UNDUH", "↓" -> {
                        g2.drawLine(7, 2, 7, 9);
                        g2.drawLine(4, 6, 7, 9);
                        g2.drawLine(10, 6, 7, 9);
                        g2.drawLine(3, 12, 11, 12);
                    }
                    case "SEGARKAN" -> {
                        g2.drawArc(2, 2, 10, 10, 40, 280);
                        g2.drawLine(9, 2, 12, 4);
                        g2.drawLine(9, 6, 12, 4);
                    }
                    case "DOKUMEN" -> {
                        g2.drawRect(3, 2, 8, 10);
                        g2.drawLine(5, 5, 9, 5);
                        g2.drawLine(5, 8, 9, 8);
                    }
                    default -> {
                        g2.drawLine(2, 7, 5, 11);
                        g2.drawLine(5, 11, 12, 3);
                    }
                }
                g2.dispose();
            }
        };
    }

    /**
     * Membuat kolom pencarian dengan teks petunjuk (placeholder) dan bingkai bersih.
     */
    public static JTextField buatInputCari(int kolom, String placeholder) {
        JTextField field = new JTextField(kolom) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(148, 163, 184));
                    g2.setFont(font(Font.ITALIC, 12.5f));
                    Insets in = getInsets();
                    g2.drawString(placeholder, in.left + 2, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        field.setFont(font(Font.PLAIN, 13f));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.repaint(); }
            @Override public void focusLost(FocusEvent e) { field.repaint(); }
        });
        return field;
    }

    public static void percantikComboBox(JComboBox<?> combo) {
        combo.setFont(font(Font.PLAIN, 12.5f));
        combo.setBackground(Color.WHITE);
    }

    /**
     * Mempercantik tampilan JTable dengan zebra striping, padding sel, dan header modern.
     */
    public static void percantikTabel(JTable tabel, int[] kolomRataKanan) {
        tabel.setRowHeight(34);
        tabel.setFont(font(Font.PLAIN, 13f));
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(new Color(241, 245, 249));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionBackground(new Color(219, 234, 254));
        tabel.setSelectionForeground(new Color(30, 58, 138));
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(new Color(248, 250, 252));
                lbl.setForeground(new Color(71, 85, 105));
                lbl.setFont(font(Font.BOLD, 12f));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)),
                        new EmptyBorder(0, 12, 0, 12)));
                lbl.setHorizontalAlignment(apakahRataKanan(column, kolomRataKanan)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return lbl;
            }
        });

        DefaultTableCellRenderer selStandar = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setHorizontalAlignment(apakahRataKanan(column, kolomRataKanan)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (isSelected) {
                    lbl.setBackground(new Color(219, 234, 254));
                    lbl.setForeground(new Color(30, 58, 138));
                    lbl.setFont(font(Font.BOLD, 13f));
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    lbl.setForeground(TEKS_UTAMA);
                    lbl.setFont(font(column == 0 ? Font.BOLD : Font.PLAIN, 13f));
                }
                return lbl;
            }
        };

        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setCellRenderer(selStandar);
        }
    }

    private static boolean apakahRataKanan(int kolom, int[] daftarKanan) {
        if (daftarKanan == null) return false;
        for (int k : daftarKanan) {
            if (k == kolom) return true;
        }
        return false;
    }

    /**
     * Membuat header gradasi kecil untuk JDialog modal agar serasi dengan jendela utama.
     */
    public static JPanel buatHeaderDialog(String judul, String subjudul) {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(15, 23, 42), getWidth(), 0, new Color(30, 58, 138)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(font(Font.BOLD, 15f));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(font(Font.PLAIN, 11.5f));
        lblSub.setForeground(new Color(191, 219, 254));

        header.add(lblJudul);
        header.add(lblSub);
        return header;
    }

    /**
     * Mengubah tampilan JTabbedPane bawaan sistem menjadi tab kapsul (pill tabs) modern
     * tanpa garis putus-putus dan lengkap dengan efek hover.
     */
    public static void percantikTab(JTabbedPane tabPane) {
        tabPane.setOpaque(false);
        tabPane.setFocusable(false);

        final int[] indeksHover = {-1};

        tabPane.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = tabPane.indexAtLocation(e.getX(), e.getY());
                if (idx != indeksHover[0]) {
                    indeksHover[0] = idx;
                    tabPane.setCursor(idx >= 0
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getDefaultCursor());
                    tabPane.repaint();
                }
            }
        });

        tabPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (indeksHover[0] != -1) {
                    indeksHover[0] = -1;
                    tabPane.setCursor(Cursor.getDefaultCursor());
                    tabPane.repaint();
                }
            }
        });

        tabPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(8, 18, 8, 18);
                tabAreaInsets = new Insets(2, 0, 6, 0);
                contentBorderInsets = new Insets(4, 0, 0, 0);
            }

            @Override
            protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
                return 40;
            }

            @Override
            protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
                return super.calculateTabWidth(tabPlacement, tabIndex, metrics) + 22;
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                              int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int lebarPill = w - 6;
                int tinggiPill = h - 4;

                if (isSelected) {
                    GradientPaint gp = new GradientPaint(
                            x, y, BIRU_UTAMA,
                            x + lebarPill, y + tinggiPill, BIRU_HOVER);
                    g2.setPaint(gp);
                    g2.fillRoundRect(x, y + 2, lebarPill, tinggiPill, 12, 12);
                } else if (tabIndex == indeksHover[0]) {
                    g2.setColor(new Color(226, 232, 240));
                    g2.fillRoundRect(x, y + 2, lebarPill, tinggiPill, 12, 12);
                    g2.setColor(new Color(203, 213, 225));
                    g2.drawRoundRect(x, y + 2, lebarPill - 1, tinggiPill - 1, 12, 12);
                } else {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(x, y + 2, lebarPill, tinggiPill, 12, 12);
                    g2.setColor(GARIS_HALUS);
                    g2.drawRoundRect(x, y + 2, lebarPill - 1, tinggiPill - 1, 12, 12);
                }
                g2.dispose();
            }

            @Override
            protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                     int tabIndex, String title, Rectangle textRect, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                Font fontTab = font(Font.BOLD, 13f);
                g2.setFont(fontTab);
                g2.setColor(isSelected ? Color.WHITE
                        : (tabIndex == indeksHover[0] ? TEKS_UTAMA : new Color(71, 85, 105)));

                Rectangle r = rects[tabIndex];
                FontMetrics fm = g2.getFontMetrics(fontTab);
                int teksX = r.x + ((r.width - 6) - fm.stringWidth(title)) / 2;
                int teksY = r.y + 2 + ((r.height - 4 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(title, teksX, teksY);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                          int x, int y, int w, int h, boolean isSelected) {
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                                               int tabIndex, Rectangle iconRect, Rectangle textRect,
                                               boolean isSelected) {
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            }
        });
    }
}
