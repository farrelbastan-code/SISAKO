package pengujian;

import org.junit.jupiter.api.Test;
import pola.DendaHarianTetap;
import pola.DendaProgresif;
import pola.SkemaDendaKost;
import static org.junit.jupiter.api.Assertions.*;

public class SkemaDendaTest {

    @Test
    void testDendaHarianTetap() {
        SkemaDendaKost skema = new DendaHarianTetap();

        assertNotNull(skema.namaSkema());
        assertEquals(0.0, skema.hitung(0), 0.01);
        assertEquals(0.0, skema.hitung(-3), 0.01);
        assertTrue(skema.hitung(1) > 0);
        assertEquals(skema.hitung(1) * 3, skema.hitung(3), 0.01);
    }

    @Test
    void testDendaProgresifLebihBesarUntukKeterlambatanLama() {
        SkemaDendaKost tetap = new DendaHarianTetap();
        SkemaDendaKost progresif = new DendaProgresif();

        double dendaTetap = tetap.hitung(14);
        double dendaProgresif = progresif.hitung(14);

        assertTrue(dendaProgresif > dendaTetap,
                "Denda progresif untuk keterlambatan 14 hari harus lebih besar daripada denda harian tetap");
    }
}
