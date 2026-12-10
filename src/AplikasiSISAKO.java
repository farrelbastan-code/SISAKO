import basisdata.*;
import berkas.EksporRekapKost;
import java.time.LocalDate;
import java.util.List;
import model.*;
import transaksi.KontrakSewa;

public class AplikasiSISAKO {
    public static void main(String[] args) {
        try {
            KamarDAO kamarDAO = DAOFactory.buatKamarDAO(DAOFactory.SumberData.MYSQL);
            PenghuniDAO penghuniDAO = DAOFactory.buatPenghuniDAO(DAOFactory.SumberData.MYSQL);
            KontrakSewaDAO kontrakDAO = DAOFactory.buatKontrakDAO(DAOFactory.SumberData.MYSQL);

            // 1. Uji Simpan & Baca Ulang (Create & Read)
            if (kamarDAO.cariKode("KMR-999") == null) {
                kamarDAO.simpan(new KamarReguler("KMR-999", "Z-99", 1, 700_000,
                        StatusKamar.TERSEDIA, 1, LocalDate.now()));
                System.out.println("BERHASIL simpan kamar uji KMR-999 ke MySQL.");
            }

            // 2. Uji Baca Seluruh Entitas dari MySQL
            List<UnitKamar> daftarKamar = kamarDAO.semua();
            List<Penghuni> daftarPenghuni = penghuniDAO.semua();
            List<KontrakSewa> daftarKontrak = kontrakDAO.semua();

            System.out.println("Jumlah kamar di MySQL   : " + daftarKamar.size());
            System.out.println("Jumlah penghuni di MySQL: " + daftarPenghuni.size());
            System.out.println("Jumlah kontrak di MySQL : " + daftarKontrak.size());

            // 3. Uji Ekspor CSV, Laporan Keuangan TXT, dan Kwitansi
            EksporRekapKost ekspor = new EksporRekapKost();
            ekspor.tulisCSVKamar("rekap_kamar_sisako.csv", daftarKamar);
            ekspor.tulisLaporanKeuangan("laporan_keuangan_sisako.txt", daftarKamar, daftarKontrak);
            if (!daftarKontrak.isEmpty()) {
                ekspor.cetakKwitansiKontrak("kwitansi_" + daftarKontrak.get(0).getNomorKontrak() + ".txt",
                        daftarKontrak.get(0));
            }
            System.out.println("SUKSES: Seluruh berkas CSV, Laporan TXT, dan Kwitansi berhasil dibuat!");

            // 4. Bersihkan data uji KMR-999 (Delete)
            kamarDAO.hapus("KMR-999");
            System.out.println("BERHASIL menghapus data uji KMR-999.");

        } catch (Exception e) {
            System.err.println("Terjadi kesalahan: " + e.getMessage());
        }
    }
}
