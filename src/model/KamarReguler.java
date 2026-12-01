// Dibantu AI untuk mengimplementasikan KamarReguler dengan aturan tarif dasar dan jadwal bersih mingguan
package model;

import java.time.LocalDate;

public class KamarReguler extends UnitKamar implements KebersihanTerjadwal {
    private static final long serialVersionUID = 1L;
    private final int kapasitasOrang;
    private final LocalDate jadwalBersihTerakhir;

    public KamarReguler(String kodeKamar, String nomorKamar, int lantai, double tarifBulanan,
                        StatusKamar statusKamar, int kapasitasOrang, LocalDate jadwalBersihTerakhir) {
        super(kodeKamar, nomorKamar, lantai, tarifBulanan, statusKamar);
        this.kapasitasOrang = kapasitasOrang;
        this.jadwalBersihTerakhir = jadwalBersihTerakhir != null ? jadwalBersihTerakhir : LocalDate.now();
    }

    @Override
    public String tipeKamar() {
        return "Reguler";
    }

    @Override
    public boolean layakHuni() {
        return statusKamar.bolehDisewa() && kapasitasOrang >= 1 && !perluPembersihan();
    }

    @Override
    public double hitungTotalBiayaBulanan() {
        return tarifBulanan;
    }

    public int getKapasitasOrang() { return kapasitasOrang; }

    @Override
    public LocalDate getJadwalBersihTerakhir() { return jadwalBersihTerakhir; }
}