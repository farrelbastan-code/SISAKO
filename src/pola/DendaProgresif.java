// Dibantu AI untuk implementasi Strategy denda progresif bertingkat
package pola;

public class DendaProgresif implements SkemaDendaKost {
    @Override
    public double hitung(long hariTerlambat) {
        if (hariTerlambat <= 0) return 0.0;
        if (hariTerlambat <= 5) {
            return hariTerlambat * 10_000.0;
        }
        return (5 * 10_000.0) + ((hariTerlambat - 5) * 30_000.0);
    }

    @Override
    public String namaSkema() {
        return "Denda Progresif (Rp 10rb/hr <=5 hr, Rp 30rb/hr >5 hr)";
    }
}