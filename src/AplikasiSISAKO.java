// Dibantu AI untuk menyusun kelas utama peluncur aplikasi desktop SISAKO di Event Dispatch Thread
import basisdata.*;
import gui.JendelaUtamaKost;
import gui.KontrolKost;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import layanan.LayananSewaKost;
import layanan.ManajemenKost;
import layanan.PemantauJatuhTempoKost;

public class AplikasiSISAKO {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            System.err.println("Menggunakan tema standar Java Swing.");
        }

        SwingUtilities.invokeLater(() -> {
            KamarDAO kamarDAO = DAOFactory.buatKamarDAO(DAOFactory.SumberData.MYSQL);
            PenghuniDAO penghuniDAO = DAOFactory.buatPenghuniDAO(DAOFactory.SumberData.MYSQL);
            KontrakSewaDAO kontrakDAO = DAOFactory.buatKontrakDAO(DAOFactory.SumberData.MYSQL);

            ManajemenKost manajemen = new ManajemenKost();
            LayananSewaKost layananSewa = new LayananSewaKost(kamarDAO, penghuniDAO, kontrakDAO, manajemen);
            KontrolKost kontrol = new KontrolKost(kamarDAO, penghuniDAO, kontrakDAO, manajemen, layananSewa);

            final JendelaUtamaKost[] jendelaHolder = new JendelaUtamaKost[1];
            PemantauJatuhTempoKost pemantau = new PemantauJatuhTempoKost(
                    manajemen, 10_000,
                    pesan -> SwingUtilities.invokeLater(() -> {
                        if (jendelaHolder[0] != null) {
                            jendelaHolder[0].perbaruiTeksStatus(pesan);
                        }
                    })
            );

            jendelaHolder[0] = new JendelaUtamaKost(kontrol, pemantau);
            jendelaHolder[0].setVisible(true);
        });
    }
}
