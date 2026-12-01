// Dibantu AI untuk mendefinisikan interface jadwal pembersihan berkala (tidak dipasang pada KamarVIP)
package model;

import java.time.LocalDate;

public interface KebersihanTerjadwal {
    LocalDate getJadwalBersihTerakhir();

    default LocalDate jadwalBersihBerikutnya() {
        return getJadwalBersihTerakhir().plusDays(7);
    }

    default boolean perluPembersihan() {
        return LocalDate.now().isAfter(jadwalBersihBerikutnya());
    }
}