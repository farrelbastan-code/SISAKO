package pengujian;

import basisdata.KoneksiKostDB;
import berkas.EksporRekapKost;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import model.KamarReguler;
import model.PengelolaKost;
import model.Penghuni;
import model.StatusKamar;
import model.UnitKamar;
import org.junit.jupiter.api.Test;
import transaksi.KontrakSewa;
import static org.junit.jupiter.api.Assertions.*;

public class KoneksiDanEksporTest {

    @Test
    void testKoneksiDatabaseMySqlAktif() throws Exception {
        assertTrue(KoneksiKostDB.getInstance().ujiKoneksi(), "Koneksi ke database MySQL SISAKO harus aktif");
        try (Connection conn = KoneksiKostDB.getInstance().getKoneksi()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
        }
    }

    @Test
    void testEksporCsvLaporanDanKwitansi() throws Exception {
        UnitKamar kamar = new KamarReguler(
                "KMR-101", "A-01", 1, 750_000, StatusKamar.dariTeks("Tersedia"), 1, LocalDate.now());
        Penghuni penghuni = new Penghuni("1271012106070001", "Budi Santoso", "081234567890", "Mahasiswa");
        PengelolaKost pengelola = new PengelolaKost("ADM-01", "Admin Utama");

           KontrakSewa kontrak = new KontrakSewa(
           "KTR-TEST-01", penghuni, pengelola, LocalDate.now(), 1);
        kontrak.tambahRincian(kamar, 1, 300_000);

        EksporRekapKost ekspor = new EksporRekapKost();
        Path fileCsv = Path.of("test_rekap_sisako.csv");
        Path fileTxt = Path.of("test_laporan_sisako.txt");
        Path fileKwitansi = Path.of("test_kwitansi_sisako.txt");

        try {
            ekspor.tulisCSVKamar(fileCsv.toString(), List.of(kamar));
            ekspor.tulisLaporanKeuangan(fileTxt.toString(), List.of(kamar), List.of(kontrak));
            ekspor.cetakKwitansiKontrak(fileKwitansi.toString(), kontrak);

            assertTrue(Files.exists(fileCsv) && Files.size(fileCsv) > 0);
            assertTrue(Files.exists(fileTxt) && Files.size(fileTxt) > 0);
            assertTrue(Files.exists(fileKwitansi) && Files.size(fileKwitansi) > 0);
        } finally {
            Files.deleteIfExists(fileCsv);
            Files.deleteIfExists(fileTxt);
            Files.deleteIfExists(fileKwitansi);
        }
    }
}
