// Dibantu AI untuk mengimplementasikan KamarAC dengan biaya perawatan AC dan kontrak MeteranListrikToken
package model;

import java.time.LocalDate;

public class KamarAC extends UnitKamar implements KebersihanTerjadwal, MeteranListrikToken {
    private static final long serialVersionUID = 1L;
    public static final double BIAYA_PERAWATAN_AC = 100_000.0;
    public static final double MIN_KWH_AC = 10.0;

    private final double dayaPK;
    private final double sisaKwh;
    private final LocalDate jadwalBersihTerakhir;

    public KamarAC(String kodeKamar, String nomorKamar, int lantai, double tarifBulanan,
                   StatusKamar statusKamar, double dayaPK, double sisaKwh,
                   LocalDate jadwalBersihTerakhir) {
        super(kodeKamar, nomorKamar, lantai, tarifBulanan, statusKamar);
        this.dayaPK = dayaPK;
        this.sisaKwh = sisaKwh;
        this.jadwalBersihTerakhir = jadwalBersihTerakhir != null ? jadwalBersihTerakhir : LocalDate.now();
    }

    @Override
    public String tipeKamar() {
        return "AC";
    }

    @Override
    public boolean layakHuni() {
        return statusKamar.bolehDisewa() && !tokenKritis() && !perluPembersihan();
    }

    @Override
    public double hitungTotalBiayaBulanan() {
        return tarifBulanan + BIAYA_PERAWATAN_AC;
    }

    public double getDayaPK() { return dayaPK; }

    @Override
    public double getSisaKwh() { return sisaKwh; }

    @Override
    public double batasMinimalKwh() { return MIN_KWH_AC; }

    @Override
    public LocalDate getJadwalBersihTerakhir() { return jadwalBersihTerakhir; }
}