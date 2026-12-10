package pengujian;

import eksepsi.KontrakSudahSelesaiException;
import java.time.LocalDate;
import model.KamarReguler;
import model.PengelolaKost;
import model.Penghuni;
import model.StatusKamar;
import model.UnitKamar;
import org.junit.jupiter.api.Test;
import pola.DendaHarianTetap;
import transaksi.KontrakSewa;
import static org.junit.jupiter.api.Assertions.*;

public class KontrakSewaTest {

    @Test
    void testPembuatanKontrakDanCheckOut() throws Exception {
        Penghuni penghuni = new Penghuni("1271012106070002", "Siti Rahma", "082111223344", "Mahasiswa");
        PengelolaKost pengelola = new PengelolaKost("ADM-01", "Admin Utama");
        UnitKamar kamar = new KamarReguler(
                "KMR-102", "A-02", 1, 800_000, StatusKamar.dariTeks("Tersedia"), 2, LocalDate.now());

               KontrakSewa kontrak = new KontrakSewa(
                "KTR-2026-001",
                penghuni,
                pengelola,
                LocalDate.now().minusMonths(1).minusDays(3),
                1
        );

        kontrak.tambahRincian(kamar, 1, 500_000);

        assertEquals("KTR-2026-001", kontrak.getNomorKontrak());
        assertEquals("Siti Rahma", kontrak.getPenghuni().getNamaLengkap());
        assertEquals(1_300_000, kontrak.totalTagihan(), 0.01);
        assertTrue(kontrak.terlambat());
        assertFalse(kontrak.sudahSelesai());

        DendaHarianTetap skema = new DendaHarianTetap();
        kontrak.selesaikanKontrak(LocalDate.now(), skema);

        assertTrue(kontrak.sudahSelesai());
        assertTrue(kontrak.getDendaDibayar() > 0);
        assertThrows(KontrakSudahSelesaiException.class, () ->
                kontrak.selesaikanKontrak(LocalDate.now(), skema));
    }
}
