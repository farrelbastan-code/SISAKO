// Dibantu AI untuk implementasi Strategy denda harian tetap
package pola;

public class DendaHarianTetap implements SkemaDendaKost {
    private static final double TARIF_PER_HARI = 15_000.0;

    @Override
    public double hitung(long hariTerlambat) {
        return Math.max(0, hariTerlambat) * TARIF_PER_HARI;
    }

    @Override
    public String namaSkema() {
        return "Denda Harian Tetap (Rp 15.000/hari)";
    }
}