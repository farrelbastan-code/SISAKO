package pengujian;

import eksepsi.DataKostTidakValidException;
import layanan.ValidatorKost;
import model.Penghuni;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PenghuniTest {

    @Test
    void testBuatPenghuniValid() {
        Penghuni p = new Penghuni("1271012106070001", "Budi Santoso", "081234567890", "Mahasiswa");

        assertEquals("1271012106070001", p.getNik());
        assertEquals("Budi Santoso", p.getNamaLengkap());
        assertEquals("081234567890", p.getNoTelepon());
        assertEquals("Mahasiswa", p.getPekerjaan());
    }

    @Test
    void testValidasiNikKosongDitolak() {
        Penghuni tidakValid = new Penghuni("", "Ani Wijaya", "081298765432", "Karyawan");
        ValidatorKost validator = new ValidatorKost();

        assertThrows(DataKostTidakValidException.class, () -> validator.validasiPenghuni(tidakValid));
    }
}
