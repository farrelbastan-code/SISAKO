// Dibantu AI untuk mendefinisikan interface DAO transaksi KontrakSewa
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.util.List;
import transaksi.KontrakSewa;

public interface KontrakSewaDAO {
    void simpan(KontrakSewa kontrak) throws KesalahanDatabaseKostException;
    void perbaruiSelesai(KontrakSewa kontrak) throws KesalahanDatabaseKostException;
    void hapus(String nomorKontrak) throws KesalahanDatabaseKostException;
    List<KontrakSewa> semua() throws KesalahanDatabaseKostException;
}
