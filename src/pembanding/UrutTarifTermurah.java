// Dibantu AI untuk membuat Comparator pengurutan berdasarkan total biaya bulanan termurah
package pembanding;

import java.util.Comparator;
import model.UnitKamar;

public class UrutTarifTermurah implements Comparator<UnitKamar> {
    @Override
    public int compare(UnitKamar a, UnitKamar b) {
        int hasilTarif = Double.compare(a.hitungTotalBiayaBulanan(), b.hitungTotalBiayaBulanan());
        if (hasilTarif != 0) return hasilTarif;
        return a.getNomorKamar().compareToIgnoreCase(b.getNomorKamar());
    }
}