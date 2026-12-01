
package transaksi;

import model.UnitKamar;

public class RincianTagihan {
    // ASOSIASI: merujuk objek UnitKamar yang dikelola terpisah
    private final UnitKamar kamar;
    private final int durasiBulan;
    private final double biayaDeposit;

    public RincianTagihan(UnitKamar kamar, int durasiBulan, double biayaDeposit) {
        this.kamar = kamar;
        this.durasiBulan = durasiBulan;
        this.biayaDeposit = biayaDeposit;
    }

    public double subtotal() {
        return (kamar.hitungTotalBiayaBulanan() * durasiBulan) + biayaDeposit;
    }

    public UnitKamar getKamar() { return kamar; }
    public int getDurasiBulan() { return durasiBulan; }
    public double getBiayaDeposit() { return biayaDeposit; }
}