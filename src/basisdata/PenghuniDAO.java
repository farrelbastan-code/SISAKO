// Dibantu AI untuk mendefinisikan interface DAO entitas Penghuni
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.util.List;
import model.Penghuni;

public interface PenghuniDAO {
    void simpan(Penghuni penghuni) throws KesalahanDatabaseKostException;
    void perbarui(Penghuni penghuni) throws KesalahanDatabaseKostException;
    void hapus(String nik) throws KesalahanDatabaseKostException;
    Penghuni cariNik(String nik) throws KesalahanDatabaseKostException;
    List<Penghuni> semua() throws KesalahanDatabaseKostException;
}
