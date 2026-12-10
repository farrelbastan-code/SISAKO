package pengujian;

import eksepsi.DataKostTidakValidException;
import java.time.LocalDate;
import layanan.ValidatorKost;
import model.KamarAC;
import model.KamarReguler;
import model.KamarVIP;
import model.StatusKamar;
import model.UnitKamar;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UnitKamarTest {

    @Test
    void testTarifDanKelayakanKamarReguler() {
        StatusKamar tersedia = StatusKamar.dariTeks("Tersedia");
        UnitKamar kamar = new KamarReguler("KMR-101", "A-01", 1, 750_000, tersedia, 1, LocalDate.now());

        assertEquals("KMR-101", kamar.getKodeKamar());
        assertEquals("A-01", kamar.getNomorKamar());
        assertEquals("Reguler", kamar.tipeKamar());
        assertEquals(750_000, kamar.hitungTotalBiayaBulanan(), 0.01);
        assertTrue(kamar.layakHuni());
    }

    @Test
    void testTarifDanTokenKamarAC() {
        StatusKamar tersedia = StatusKamar.dariTeks("Tersedia");
        KamarAC kamarLayak = new KamarAC("KMR-201", "B-01", 2, 1_200_000, tersedia, 0.5, 45.0, LocalDate.now());

        assertEquals(1_200_000 + KamarAC.BIAYA_PERAWATAN_AC, kamarLayak.hitungTotalBiayaBulanan(), 0.01);
        assertTrue(kamarLayak.layakHuni());

        KamarAC kamarTokenKritis = new KamarAC("KMR-202", "B-02", 2, 1_250_000, tersedia, 1.0, 2.0, LocalDate.now());
        assertFalse(kamarTokenKritis.layakHuni(),
                "Kamar AC dengan sisa kWh di bawah batas minimal harus berstatus tidak layak huni");
    }

    @Test
    void testTarifDanKelayakanKamarVIP() {
        StatusKamar tersedia = StatusKamar.dariTeks("Tersedia");
        KamarVIP vip = new KamarVIP("KMR-301", "V-01", 3, 1_800_000, tersedia, true, 60.0);

        assertEquals(1_800_000 + KamarVIP.BIAYA_LAYANAN_VIP, vip.hitungTotalBiayaBulanan(), 0.01);
        assertTrue(vip.layakHuni());
    }

    @Test
    void testValidasiTarifNegatifDitolak() {
        StatusKamar tersedia = StatusKamar.dariTeks("Tersedia");
        UnitKamar kamarTidakValid = new KamarReguler("KMR-999", "Z-99", 1, -500_000, tersedia, 1, LocalDate.now());
        ValidatorKost validator = new ValidatorKost();

        assertThrows(DataKostTidakValidException.class, () -> validator.validasiKamar(kamarTidakValid));
    }
}
