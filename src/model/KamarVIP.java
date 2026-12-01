// Dibantu AI untuk mengimplementasikan KamarVIP dengan biaya layanan VIP dan syarat kamar mandi dalam
package model;

public class KamarVIP extends UnitKamar implements MeteranListrikToken {
    private static final long serialVersionUID = 1L;
    public static final double BIAYA_LAYANAN_VIP = 250_000.0;
    public static final double MIN_KWH_VIP = 15.0;

    private final boolean kamarMandiDalam;
    private final double sisaKwh;

    public KamarVIP(String kodeKamar, String nomorKamar, int lantai, double tarifBulanan,
                    StatusKamar statusKamar, boolean kamarMandiDalam, double sisaKwh) {
        super(kodeKamar, nomorKamar, lantai, tarifBulanan, statusKamar);
        this.kamarMandiDalam = kamarMandiDalam;
        this.sisaKwh = sisaKwh;
    }

    @Override
    public String tipeKamar() {
        return "VIP";
    }

    @Override
    public boolean layakHuni() {
        return statusKamar.bolehDisewa() && kamarMandiDalam && !tokenKritis();
    }

    @Override
    public double hitungTotalBiayaBulanan() {
        return tarifBulanan + BIAYA_LAYANAN_VIP;
    }

    public boolean isKamarMandiDalam() { return kamarMandiDalam; }

    @Override
    public double getSisaKwh() { return sisaKwh; }

    @Override
    public double batasMinimalKwh() { return MIN_KWH_VIP; }
}