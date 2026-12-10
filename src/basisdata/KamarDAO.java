// Dibantu AI untuk mendefinisikan interface DAO entitas UnitKamar tanpa ketergantungan JDBC
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.util.List;
import model.UnitKamar;

public interface KamarDAO {
    void simpan(UnitKamar kamar) throws KesalahanDatabaseKostException;
    void perbarui(UnitKamar kamar) throws KesalahanDatabaseKostException;
    void hapus(String kodeKamar) throws KesalahanDatabaseKostException;
    UnitKamar cariKode(String kodeKamar) throws KesalahanDatabaseKostException;
    List<UnitKamar> semua() throws KesalahanDatabaseKostException;
}
