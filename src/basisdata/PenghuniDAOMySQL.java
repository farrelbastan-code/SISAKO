// Dibantu AI untuk mengimplementasikan CRUD PenghuniDAOMySQL memakai PreparedStatement
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Penghuni;

public class PenghuniDAOMySQL implements PenghuniDAO {

    private Connection koneksi() throws SQLException {
        return KoneksiKostDB.getInstance().getKoneksi();
    }

    @Override
    public void simpan(Penghuni p) throws KesalahanDatabaseKostException {
        String sql = "INSERT INTO penghuni (nik, nama_lengkap, no_telepon, pekerjaan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNik());
            ps.setString(2, p.getNamaLengkap());
            ps.setString(3, p.getNoTelepon());
            ps.setString(4, p.getPekerjaan());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal menyimpan data penghuni " + p.getNamaLengkap() + ".", e);
        }
    }

    @Override
    public void perbarui(Penghuni p) throws KesalahanDatabaseKostException {
        String sql = "UPDATE penghuni SET nama_lengkap=?, no_telepon=?, pekerjaan=? WHERE nik=?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getNoTelepon());
            ps.setString(3, p.getPekerjaan());
            ps.setString(4, p.getNik());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal memperbarui data penghuni NIK " + p.getNik() + ".", e);
        }
    }

    @Override
    public void hapus(String nik) throws KesalahanDatabaseKostException {
        String sql = "DELETE FROM penghuni WHERE nik = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, nik);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException(
                    "Gagal menghapus penghuni NIK " + nik + ". Penghuni masih memiliki riwayat kontrak sewa.", e);
        }
    }

    @Override
    public Penghuni cariNik(String nik) throws KesalahanDatabaseKostException {
        String sql = "SELECT * FROM penghuni WHERE nik = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, nik);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bentukPenghuni(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal mencari data penghuni NIK " + nik + ".", e);
        }
    }

    @Override
    public List<Penghuni> semua() throws KesalahanDatabaseKostException {
        String sql = "SELECT * FROM penghuni ORDER BY nama_lengkap ASC";
        List<Penghuni> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentukPenghuni(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal memuat daftar penghuni dari database.", e);
        }
    }

    private Penghuni bentukPenghuni(ResultSet rs) throws SQLException {
        return new Penghuni(
                rs.getString("nik"),
                rs.getString("nama_lengkap"),
                rs.getString("no_telepon"),
                rs.getString("pekerjaan")
        );
    }
}
