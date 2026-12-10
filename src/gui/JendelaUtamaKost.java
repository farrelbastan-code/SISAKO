// Dibantu AI untuk menyusun JendelaUtamaKost v1.5 dengan tab kapsul modern, kartu KPI, dan ikon vektor
package gui;

import eksepsi.SisakoException;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import layanan.PemantauJatuhTempoKost;
import model.Penghuni;
import model.UnitKamar;
import pola.DendaHarianTetap;
import pola.DendaProgresif;
import pola.SkemaDendaKost;
import transaksi.KontrakSewa;

public class JendelaUtamaKost extends JFrame {
    private final transient KontrolKost kontrol;
    private final transient PemantauJatuhTempoKost pemantau;

    // Komponen Dashboard KPI Cards
    private final JLabel nilaiTotalKamar = new JLabel("0");
    private final JLabel nilaiKamarTersedia = new JLabel("0");
    private final JLabel nilaiKamarTerisi = new JLabel("0");
    private final JLabel nilaiPendapatan = new JLabel("Rp 0");

    // Komponen Tab Unit Kamar
    private final ModelTabelKamar modelKamar = new ModelTabelKamar();
    private final JTable tabelKamar = new JTable(modelKamar);
    private final JTextField isiCariKamar = GayaUI.buatInputCari(16, "Cari kode, nomor, atau tipe...");
    private final JComboBox<String> filterTipeKamar = new JComboBox<>(new String[]{"Semua", "Reguler", "AC", "VIP"});
    private final JComboBox<String> urutKamarBox = new JComboBox<>(new String[]{"Status & Nomor", "Tarif Termurah"});

    // Komponen Tab Data Penghuni
    private final ModelTabelPenghuni modelPenghuni = new ModelTabelPenghuni();
    private final JTable tabelPenghuni = new JTable(modelPenghuni);
    private final JTextField isiCariPenghuni = GayaUI.buatInputCari(20, "Cari NIK, nama, atau pekerjaan...");

    // Komponen Tab Transaksi Sewa & Check-Out
    private final ModelTabelKontrak modelKontrak = new ModelTabelKontrak();
    private final JTable tabelKontrak = new JTable(modelKontrak);
    private final JComboBox<SkemaDendaKost> pilihSkemaDenda = new JComboBox<>(
            new SkemaDendaKost[]{new DendaHarianTetap(), new DendaProgresif()});

    private final JLabel labelStatus = new JLabel("Menyiapkan aplikasi SISAKO...");

    public JendelaUtamaKost(KontrolKost kontrol, PemantauJatuhTempoKost pemantau) {
        super("SISAKO — Sistem Informasi Sewa dan Administrasi Tempat Kost");
        GayaUI.terapkanTemaGlobal();
        this.kontrol = kontrol;
        this.pemantau = pemantau;

        susunTampilan();
        kontrol.tambahPengamat(this::segarkanSeluruhTampilan);
        muatDataAsync();

        if (this.pemantau != null) {
            this.pemantau.mulai();
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);
    }

    private void susunTampilan() {
        getContentPane().setBackground(GayaUI.LATAR_UTAMA);
        setLayout(new BorderLayout(0, 6));
        add(buatPanelHeaderDanKPI(), BorderLayout.NORTH);

        JTabbedPane tabUtama = new JTabbedPane();
        tabUtama.setBorder(new EmptyBorder(4, 16, 8, 16));
        tabUtama.setBackground(GayaUI.LATAR_UTAMA);
        tabUtama.addTab("Manajemen Unit Kamar", buatTabKamar());
        tabUtama.addTab("Data Penghuni", buatTabPenghuni());
        tabUtama.addTab("Transaksi Sewa & Check-Out", buatTabKontrak());
        GayaUI.percantikTab(tabUtama);
        add(tabUtama, BorderLayout.CENTER);

        add(buatFooterStatus(), BorderLayout.SOUTH);
    }

    private JPanel buatPanelHeaderDanKPI() {
        JPanel wadahAtas = new JPanel(new BorderLayout());
        wadahAtas.setBackground(GayaUI.LATAR_UTAMA);

        JPanel banner = GayaUI.buatHeaderBanner(
                "SISAKO — Sistem Informasi Sewa dan Administrasi Tempat Kost",
                "Dashboard Pengelolaan Inventaris Kamar, Data Penghuni, Kontrak Sewa, & Laporan Keuangan");

        JPanel panelKPI = new JPanel(new GridLayout(1, 4, 14, 0));
        panelKPI.setBackground(GayaUI.LATAR_UTAMA);
        panelKPI.setBorder(new EmptyBorder(14, 16, 8, 16));

        panelKPI.add(GayaUI.buatKartuKPI("TOTAL UNIT KAMAR", nilaiTotalKamar,
                "Seluruh kamar terdaftar", new Color(37, 99, 235), new Color(219, 234, 254), "TOTAL"));
        panelKPI.add(GayaUI.buatKartuKPI("KAMAR TERSEDIA", nilaiKamarTersedia,
                "Unit kosong siap huni", new Color(5, 150, 105), new Color(209, 250, 229), "TERSEDIA"));
        panelKPI.add(GayaUI.buatKartuKPI("KAMAR TERISI", nilaiKamarTerisi,
                "Sedang aktif disewa", new Color(220, 38, 38), new Color(254, 226, 226), "TERISI"));
        panelKPI.add(GayaUI.buatKartuKPI("TOTAL PENDAPATAN SEWA", nilaiPendapatan,
                "Akumulasi sewa & denda", new Color(124, 58, 237), new Color(237, 233, 254), "OMZET"));

        wadahAtas.add(banner, BorderLayout.NORTH);
        wadahAtas.add(panelKPI, BorderLayout.CENTER);
        return wadahAtas;
    }

    private JPanel buatFooterStatus() {
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(Color.WHITE);
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GayaUI.GARIS_HALUS),
                new EmptyBorder(7, 18, 7, 18)));

        labelStatus.setFont(GayaUI.font(Font.PLAIN, 12f));
        labelStatus.setForeground(new Color(51, 65, 85));

        JLabel infoVersi = new JLabel("SISAKO Desktop v1.5  •  Arsitektur MVC & DAO MySQL");
        infoVersi.setFont(GayaUI.font(Font.BOLD, 11.5f));
        infoVersi.setForeground(GayaUI.TEKS_SEKUNDER);

        panelBawah.add(labelStatus, BorderLayout.WEST);
        panelBawah.add(infoVersi, BorderLayout.EAST);
        return panelBawah;
    }

    // --- TAB UNIT KAMAR ---
    private JPanel buatTabKamar() {
        JPanel kartu = GayaUI.buatWadahKartu();

        GayaUI.percantikComboBox(filterTipeKamar);
        GayaUI.percantikComboBox(urutKamarBox);

        JButton btnCari = GayaUI.buatTombol("Cari", GayaUI.GayaTombol.NETRAL, "CARI");
        JButton btnTambah = GayaUI.buatTombol("Tambah Kamar", GayaUI.GayaTombol.PRIMER, "TAMBAH");
        JButton btnUbah = GayaUI.buatTombol("Ubah", GayaUI.GayaTombol.NETRAL, "UBAH");
        JButton btnHapus = GayaUI.buatTombol("Hapus", GayaUI.GayaTombol.BAHAYA, "HAPUS");
        JButton btnEkspor = GayaUI.buatTombol("Ekspor CSV & Laporan", GayaUI.GayaTombol.SUKSES, "UNDUH");
        JButton btnMuat = GayaUI.buatTombol("Muat Ulang", GayaUI.GayaTombol.NETRAL, "SEGARKAN");

        // Aturan Job Sheet 9: setiap ActionListener hanya 1 baris pemanggilan method
        isiCariKamar.addActionListener(e -> aksiSaringKamar());
        btnCari.addActionListener(e -> aksiSaringKamar());
        filterTipeKamar.addActionListener(e -> aksiSaringKamar());
        urutKamarBox.addActionListener(e -> aksiSaringKamar());
        btnTambah.addActionListener(e -> aksiTambahKamar());
        btnUbah.addActionListener(e -> aksiUbahKamar());
        btnHapus.addActionListener(e -> aksiHapusKamar());
        btnEkspor.addActionListener(e -> aksiEksporLaporan());
        btnMuat.addActionListener(e -> muatDataAsync());

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        kiri.add(isiCariKamar);
        kiri.add(btnCari);
        kiri.add(new JLabel("  Tipe:"));
        kiri.add(filterTipeKamar);
        kiri.add(new JLabel("  Urut:"));
        kiri.add(urutKamarBox);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(btnTambah);
        kanan.add(btnUbah);
        kanan.add(btnHapus);
        kanan.add(btnEkspor);
        kanan.add(btnMuat);

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        GayaUI.percantikTabel(tabelKamar, new int[]{4, 5});
        tabelKamar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        StatusCellRenderer pewarna = new StatusCellRenderer();
        tabelKamar.getColumnModel().getColumn(7).setCellRenderer(pewarna);
        tabelKamar.getColumnModel().getColumn(8).setCellRenderer(pewarna);

        JScrollPane gulir = new JScrollPane(tabelKamar);
        gulir.setBorder(BorderFactory.createLineBorder(GayaUI.GARIS_HALUS));
        gulir.getViewport().setBackground(Color.WHITE);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    // --- TAB DATA PENGHUNI ---
    private JPanel buatTabPenghuni() {
        JPanel kartu = GayaUI.buatWadahKartu();

        JButton btnCari = GayaUI.buatTombol("Cari Penghuni", GayaUI.GayaTombol.NETRAL, "CARI");
        JButton btnTambah = GayaUI.buatTombol("Tambah Penghuni", GayaUI.GayaTombol.PRIMER, "TAMBAH");
        JButton btnUbah = GayaUI.buatTombol("Ubah Data", GayaUI.GayaTombol.NETRAL, "UBAH");
        JButton btnHapus = GayaUI.buatTombol("Hapus", GayaUI.GayaTombol.BAHAYA, "HAPUS");

        isiCariPenghuni.addActionListener(e -> aksiCariPenghuni());
        btnCari.addActionListener(e -> aksiCariPenghuni());
        btnTambah.addActionListener(e -> aksiTambahPenghuni());
        btnUbah.addActionListener(e -> aksiUbahPenghuni());
        btnHapus.addActionListener(e -> aksiHapusPenghuni());

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        kiri.add(isiCariPenghuni);
        kiri.add(btnCari);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(btnTambah);
        kanan.add(btnUbah);
        kanan.add(btnHapus);

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        GayaUI.percantikTabel(tabelPenghuni, null);
        tabelPenghuni.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane gulir = new JScrollPane(tabelPenghuni);
        gulir.setBorder(BorderFactory.createLineBorder(GayaUI.GARIS_HALUS));
        gulir.getViewport().setBackground(Color.WHITE);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    // --- TAB TRANSAKSI SEWA & CHECK-OUT ---
    private JPanel buatTabKontrak() {
        JPanel kartu = GayaUI.buatWadahKartu();

        GayaUI.percantikComboBox(pilihSkemaDenda);
        pilihSkemaDenda.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SkemaDendaKost s) setText(s.namaSkema());
                return this;
            }
        });

        JButton btnCheckIn = GayaUI.buatTombol("Check-In (Sewa Baru)", GayaUI.GayaTombol.PRIMER, "TAMBAH");
        JButton btnCheckOut = GayaUI.buatTombol("Check-Out (Selesai)", GayaUI.GayaTombol.SUKSES, "CEKLIS");
        JButton btnKwitansi = GayaUI.buatTombol("Cetak Kwitansi (.txt)", GayaUI.GayaTombol.NETRAL, "DOKUMEN");
        JButton btnHapusKontrak = GayaUI.buatTombol("Hapus Riwayat", GayaUI.GayaTombol.BAHAYA, "HAPUS");

        pilihSkemaDenda.addActionListener(e -> aksiGantiSkemaDenda());
        btnCheckIn.addActionListener(e -> aksiCheckIn());
        btnCheckOut.addActionListener(e -> aksiCheckOut());
        btnKwitansi.addActionListener(e -> aksiCetakKwitansi());
        btnHapusKontrak.addActionListener(e -> aksiHapusKontrak());

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        kiri.setOpaque(false);
        kiri.add(btnCheckIn);
        kiri.add(btnCheckOut);
        kiri.add(new JLabel("  Skema Denda:"));
        kiri.add(pilihSkemaDenda);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kanan.setOpaque(false);
        kanan.add(btnKwitansi);
        kanan.add(btnHapusKontrak);

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        GayaUI.percantikTabel(tabelKontrak, new int[]{5, 6});
        tabelKontrak.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelKontrak.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());

        JScrollPane gulir = new JScrollPane(tabelKontrak);
        gulir.setBorder(BorderFactory.createLineBorder(GayaUI.GARIS_HALUS));
        gulir.getViewport().setBackground(Color.WHITE);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    // --- OPERASI ASINKRON & PEMBARUAN OBSERVER ---

    private void muatDataAsync() {
        labelStatus.setText("Memuat data kamar, penghuni, dan kontrak dari MySQL...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                kontrol.muatSemuaDariDatabase();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    segarkanSeluruhTampilan();
                    labelStatus.setText("Data berhasil dimuat dan disinkronkan dari MySQL.");
                } catch (Exception ex) {
                    tampilkanGalat(ex.getCause() != null ? ex.getCause() : ex);
                }
            }
        }.execute();
    }

    private void segarkanSeluruhTampilan() {
        aksiSaringKamar();
        modelPenghuni.muat(kontrol.daftarPenghuniTampil(isiCariPenghuni.getText()));
        modelKontrak.muat(kontrol.daftarKontrakTampil());

        nilaiTotalKamar.setText(String.valueOf(kontrol.totalKamar()));
        nilaiKamarTersedia.setText(String.valueOf(kontrol.kamarTersedia()));
        nilaiKamarTerisi.setText(String.valueOf(kontrol.kamarTerisi()));
        nilaiPendapatan.setText(String.format("Rp %,.0f", kontrol.totalPendapatan()));
    }

    public void perbaruiTeksStatus(String teks) {
        labelStatus.setText(teks);
    }

    // --- AKSI TAB UNIT KAMAR ---

    private void aksiSaringKamar() {
        boolean termurah = urutKamarBox.getSelectedIndex() == 1;
        List<UnitKamar> hasil = kontrol.daftarKamarTampil(
                isiCariKamar.getText(), (String) filterTipeKamar.getSelectedItem(), termurah);
        modelKamar.muat(hasil);
    }

    private void aksiTambahKamar() {
        DialogKamar dialog = new DialogKamar(this, null);
        dialog.setVisible(true);
        UnitKamar baru = dialog.getHasil();
        if (baru == null) return;
        simpanKamarAsync(baru, true);
    }

    private void aksiUbahKamar() {
        UnitKamar terpilih = modelKamar.barisKe(tabelKamar.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris unit kamar yang ingin diubah terlebih dahulu.");
            return;
        }
        DialogKamar dialog = new DialogKamar(this, terpilih);
        dialog.setVisible(true);
        UnitKamar diubah = dialog.getHasil();
        if (diubah == null) return;
        simpanKamarAsync(diubah, false);
    }

    private void simpanKamarAsync(UnitKamar kamar, boolean baru) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                if (baru) kontrol.tambahKamar(kamar);
                else kontrol.perbaruiKamar(kamar);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    labelStatus.setText("Unit kamar " + kamar.getKodeKamar() + " berhasil disimpan.");
                } catch (Exception ex) {
                    tampilkanGalat(ex.getCause() != null ? ex.getCause() : ex);
                }
            }
        }.execute();
    }

    private void aksiHapusKamar() {
        UnitKamar terpilih = modelKamar.barisKe(tabelKamar.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih unit kamar yang akan dihapus terlebih dahulu.");
            return;
        }
        int tanya = JOptionPane.showConfirmDialog(this,
                "Hapus unit kamar " + terpilih.getKodeKamar() + " (" + terpilih.getNomorKamar() + ")?",
                "Konfirmasi Hapus Kamar", JOptionPane.YES_NO_OPTION);
        if (tanya != JOptionPane.YES_OPTION) return;

        try {
            kontrol.hapusKamar(terpilih);
            labelStatus.setText("Kamar " + terpilih.getKodeKamar() + " telah dihapus.");
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiEksporLaporan() {
        try {
            kontrol.eksporRekapDanLaporan("rekap_kamar_sisako.csv", "laporan_keuangan_sisako.txt");
            JOptionPane.showMessageDialog(this,
                    "Berhasil mengekspor data ke:\n- rekap_kamar_sisako.csv\n- laporan_keuangan_sisako.txt",
                    "Ekspor Laporan Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            tampilkanGalat(ex);
        }
    }

    // --- AKSI TAB PENGHUNI ---

    private void aksiCariPenghuni() {
        modelPenghuni.muat(kontrol.daftarPenghuniTampil(isiCariPenghuni.getText()));
    }

    private void aksiTambahPenghuni() {
        DialogPenghuni dialog = new DialogPenghuni(this, null);
        dialog.setVisible(true);
        Penghuni baru = dialog.getHasil();
        if (baru == null) return;
        try {
            kontrol.tambahPenghuni(baru);
            labelStatus.setText("Penghuni " + baru.getNamaLengkap() + " berhasil ditambahkan.");
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiUbahPenghuni() {
        Penghuni terpilih = modelPenghuni.barisKe(tabelPenghuni.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris penghuni yang akan diubah terlebih dahulu.");
            return;
        }
        DialogPenghuni dialog = new DialogPenghuni(this, terpilih);
        dialog.setVisible(true);
        Penghuni diubah = dialog.getHasil();
        if (diubah == null) return;
        try {
            kontrol.perbaruiPenghuni(diubah);
            labelStatus.setText("Data penghuni " + diubah.getNamaLengkap() + " diperbarui.");
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiHapusPenghuni() {
        Penghuni terpilih = modelPenghuni.barisKe(tabelPenghuni.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih data penghuni yang ingin dihapus.");
            return;
        }
        int tanya = JOptionPane.showConfirmDialog(this,
                "Hapus data penghuni " + terpilih.getNamaLengkap() + " (NIK: " + terpilih.getNik() + ")?",
                "Konfirmasi Hapus Penghuni", JOptionPane.YES_NO_OPTION);
        if (tanya != JOptionPane.YES_OPTION) return;

        try {
            kontrol.hapusPenghuni(terpilih);
            labelStatus.setText("Data penghuni " + terpilih.getNamaLengkap() + " telah dihapus.");
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    // --- AKSI TAB TRANSAKSI SEWA & CHECK-OUT ---

    private void aksiGantiSkemaDenda() {
        modelKontrak.aturSkemaDenda((SkemaDendaKost) pilihSkemaDenda.getSelectedItem());
    }

    private void aksiCheckIn() {
        List<Penghuni> daftarPenghuni = kontrol.semuaPenghuni();
        List<UnitKamar> kamarSiap = kontrol.kamarSiapSewa();
        if (daftarPenghuni.isEmpty() || kamarSiap.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pastikan minimal ada 1 data penghuni dan 1 unit kamar berstatus Tersedia & Siap Huni.");
            return;
        }
        DialogSewaKamar dialog = new DialogSewaKamar(this, daftarPenghuni, kamarSiap);
        dialog.setVisible(true);
        if (!dialog.isDisetujui()) return;

        try {
            KontrakSewa k = kontrol.prosesCheckIn(
                    dialog.getPenghuniTerpilih(),
                    dialog.getKamarTerpilih(),
                    dialog.getDurasiBulan(),
                    dialog.getBiayaDeposit());
            JOptionPane.showMessageDialog(this,
                    "Check-In berhasil! Nomor Kontrak: " + k.getNomorKontrak()
                            + "\nStatus kamar otomatis berubah menjadi TERISI.",
                    "Transaksi Sewa Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal biaya deposit harus berupa angka.",
                    "Masukan Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiCheckOut() {
        KontrakSewa terpilih = modelKontrak.barisKe(tabelKontrak.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris kontrak sewa yang akan di-Check-Out.");
            return;
        }
        SkemaDendaKost skema = (SkemaDendaKost) pilihSkemaDenda.getSelectedItem();
        double estimasiDenda = terpilih.hitungDenda(skema);

        int tanya = JOptionPane.showConfirmDialog(this,
                String.format("Selesaikan kontrak %s atas nama %s?\nDenda keterlambatan: Rp %,.0f\nStatus kamar akan kembali menjadi TERSEDIA.",
                        terpilih.getNomorKontrak(), terpilih.getPenghuni().getNamaLengkap(), estimasiDenda),
                "Konfirmasi Check-Out", JOptionPane.YES_NO_OPTION);
        if (tanya != JOptionPane.YES_OPTION) return;

        try {
            KontrakSewa selesai = kontrol.prosesCheckOut(terpilih, skema);
            JOptionPane.showMessageDialog(this,
                    String.format("Check-Out selesai untuk kontrak %s.\nTotal Denda Dibayar: Rp %,.0f",
                            selesai.getNomorKontrak(), selesai.getDendaDibayar()),
                    "Check-Out Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiCetakKwitansi() {
        KontrakSewa terpilih = modelKontrak.barisKe(tabelKontrak.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih kontrak sewa yang ingin dicetak kwitansinya.");
            return;
        }
        String namaBerkas = "kwitansi_" + terpilih.getNomorKontrak() + ".txt";
        try {
            kontrol.cetakKwitansi(namaBerkas, terpilih);
            JOptionPane.showMessageDialog(this, "Kwitansi berhasil dicetak ke berkas: " + namaBerkas);
        } catch (Exception ex) {
            tampilkanGalat(ex);
        }
    }

    private void aksiHapusKontrak() {
        KontrakSewa terpilih = modelKontrak.barisKe(tabelKontrak.getSelectedRow());
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih kontrak yang ingin dihapus dari daftar.");
            return;
        }
        int tanya = JOptionPane.showConfirmDialog(this,
                "Hapus data kontrak " + terpilih.getNomorKontrak() + "?",
                "Konfirmasi Hapus Kontrak", JOptionPane.YES_NO_OPTION);
        if (tanya != JOptionPane.YES_OPTION) return;

        try {
            kontrol.hapusKontrak(terpilih);
            labelStatus.setText("Kontrak " + terpilih.getNomorKontrak() + " berhasil dihapus.");
        } catch (SisakoException ex) {
            tampilkanGalat(ex);
        }
    }

    private void tampilkanGalat(Throwable e) {
        JOptionPane.showMessageDialog(this, e.getMessage(),
                "Peringatan SISAKO", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void dispose() {
        if (pemantau != null) pemantau.hentikan();
        super.dispose();
    }
}
