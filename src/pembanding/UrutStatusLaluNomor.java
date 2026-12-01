// Dibantu AI untuk membuat Comparator berlapis pengurutan status layak huni lalu nomor kamar
package pembanding;

import java.util.Comparator;
import model.UnitKamar;

public class UrutStatusLaluNomor implements Comparator<UnitKamar> {
    @Override
    public int compare(UnitKamar a, UnitKamar b) {
        int hasilStatus = Boolean.compare(b.layakHuni(), a.layakHuni());
        if (hasilStatus != 0) return hasilStatus;
        return a.getNomorKamar().compareToIgnoreCase(b.getNomorKamar());
    }
}