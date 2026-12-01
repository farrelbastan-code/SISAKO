// Dibantu AI untuk menerapkan Singleton Pattern pada pengelola koneksi MySQL SISAKO
package basisdata;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiKostDB {
    private static KoneksiKostDB instance;

    private String url = "jdbc:mysql://localhost:3306/sisako?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private String pengguna = "root";
    private String sandi = "";
    private Connection koneksi;

    private KoneksiKostDB() {
    }

    public static synchronized KoneksiKostDB getInstance() {
        if (instance == null) {
            instance = new KoneksiKostDB();
        }
        return instance;
    }

    public void aturKonfigurasi(String url, String pengguna, String sandi) {
        this.url = url;
        this.pengguna = pengguna;
        this.sandi = sandi;
        this.koneksi = null;
    }

    public Connection getKoneksi() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            koneksi = DriverManager.getConnection(url, pengguna, sandi);
        }
        return koneksi;
    }

    public boolean ujiKoneksi() {
        try {
            Connection conn = getKoneksi();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke MySQL SISAKO: " + e.getMessage());
            return false;
        }
    }
}