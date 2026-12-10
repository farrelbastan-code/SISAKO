import basisdata.*;
import java.time.LocalDate;
import layanan.*;
import model.*;
import pola.DendaProgresif;
import transaksi.KontrakSewa;

public class AplikasiSISAKO {
    public static void main(String[] args) {
        try {
            KamarDAO kamarDAO = DAOFactory.buatKamarDAO(DAOFactory.SumberData.MYSQL);
            PenghuniDAO penghuniDAO = DAOFactory.buatPenghuniDAO(DAOFactory.SumberData.MYSQL);
            KontrakSewaDAO kontrakDAO = DAOFactory.buatKontrakDAO(DAOFactory.SumberData.MYSQL);

            ManajemenKost manajemen = new ManajemenKost();
            manajemen.muatUlangKamar(kamarDAO.semua());
            manajemen.muatUlangPenghuni(penghuniDAO.semua());
            manajemen.muatUlangKontrak(kontrakDAO.semua());

            LayananSewaKost layananSewa = new LayananSewaKost(kamarDAO, penghuniDAO, kontrakDAO, manajemen);

            // 1. Jalankan thread pemantau latar belakang
            PemantauJatuhTempoKost pemantau = new PemantauJatuhTempoKost(
                    manajemen, 2_000, pesan -> System.out.println("[THREAD] " + pesan));
            pemantau.mulai();

            // 2. Uji transaksi Check-In pada kamar KMR-101 (A-01)
            UnitKamar kamarUji = manajemen.cariKamarByKode("KMR-101");
            Penghuni penyewaUji = manajemen.cariPenghuniByNik("1271011508050002");
            PengelolaKost admin = new PengelolaKost("ADM-01", "Admin Kost");

            KontrakSewa kontrakBaru = layananSewa.prosesCheckIn(penyewaUji, admin, kamarUji, 1, 250_000);
            System.out.println("Check-In Sukses: " + kontrakBaru.getNomorKontrak()
                    + " | Status KMR-101 sekarang: " + kamarUji.getStatusKamar().getLabel());

            // 3. Uji transaksi Check-Out dan bersihkan kontrak uji
            layananSewa.prosesCheckOut(kontrakBaru, LocalDate.now(), new DendaProgresif());
            System.out.println("Check-Out Sukses | Status KMR-101 kembali: " + kamarUji.getStatusKamar().getLabel());
            kontrakDAO.hapus(kontrakBaru.getNomorKontrak());

            pemantau.hentikan();
            System.out.println("SUKSES: Seluruh layanan bisnis dan thread pemantau berjalan baik!");
        } catch (Exception e) {
            System.err.println("Galat layanan: " + e.getMessage());
        }
    }
}
