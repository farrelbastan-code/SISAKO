// Dibantu AI untuk menerapkan Factory Method dalam pembuatan objek DAO SISAKO
package basisdata;

public class DAOFactory {
    public enum SumberData {
        MYSQL
    }

    public static KamarDAO buatKamarDAO(SumberData sumber) {
        return switch (sumber) {
            case MYSQL -> new KamarDAOMySQL();
        };
    }

    public static PenghuniDAO buatPenghuniDAO(SumberData sumber) {
        return switch (sumber) {
            case MYSQL -> new PenghuniDAOMySQL();
        };
    }

    public static KontrakSewaDAO buatKontrakDAO(SumberData sumber) {
        return switch (sumber) {
            case MYSQL -> new KontrakSewaDAOMySQL();
        };
    }
}
