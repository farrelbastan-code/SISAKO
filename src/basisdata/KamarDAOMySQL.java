// Dibantu AI untuk mengimplementasikan CRUD KamarDAOMySQL memakai PreparedStatement dan try-with-resources
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class KamarDAOMySQL implements KamarDAO {

    private Connection koneksi() throws SQLException {
        return KoneksiKostDB.getInstance().getKoneksi();
    }

    @Override
    public void simpan(UnitKamar kamar) throws KesalahanDatabaseKostException {
        String sql = "INSERT INTO kamar (kode_kamar, nomor_kamar, lantai, tipe_kamar, tarif_bulanan, "
                   + "status_kamar, kapasitas_orang, daya_pk, sisa_kwh, kamar_mandi_dalam, jadwal_bersih_terakhir) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            isiParameter(ps, kamar, false);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal menyimpan data kamar " + kamar.getKodeKamar() + ".", e);
        }
    }

    @Override
    public void perbarui(UnitKamar kamar) throws KesalahanDatabaseKostException {
        String sql = "UPDATE kamar SET nomor_kamar=?, lantai=?, tipe_kamar=?, tarif_bulanan=?, "
                   + "status_kamar=?, kapasitas_orang=?, daya_pk=?, sisa_kwh=?, kamar_mandi_dalam=?, "
                   + "jadwal_bersih_terakhir=? WHERE kode_kamar=?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            isiParameter(ps, kamar, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal memperbarui data kamar " + kamar.getKodeKamar() + ".", e);
        }
    }

    @Override
    public void hapus(String kodeKamar) throws KesalahanDatabaseKostException {
        String sql = "DELETE FROM kamar WHERE kode_kamar = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kodeKamar);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException(
                    "Gagal menghapus kamar " + kodeKamar + ". Pastikan kamar tidak sedang terikat kontrak sewa.", e);
        }
    }

    @Override
    public UnitKamar cariKode(String kodeKamar) throws KesalahanDatabaseKostException {
        String sql = "SELECT * FROM kamar WHERE kode_kamar = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kodeKamar);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return bentukKamar(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal mencari kamar " + kodeKamar + ".", e);
        }
    }

    @Override
    public List<UnitKamar> semua() throws KesalahanDatabaseKostException {
        String sql = "SELECT * FROM kamar ORDER BY kode_kamar ASC";
        List<UnitKamar> hasil = new ArrayList<>();
        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(bentukKamar(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal memuat seluruh data kamar dari database.", e);
        }
    }

    private void isiParameter(PreparedStatement ps, UnitKamar k, boolean modeUpdate) throws SQLException {
        int idx = 1;
        if (!modeUpdate) {
            ps.setString(idx++, k.getKodeKamar());
        }
        ps.setString(idx++, k.getNomorKamar());
        ps.setInt(idx++, k.getLantai());
        ps.setString(idx++, k.tipeKamar());
        ps.setDouble(idx++, k.getTarifBulanan());
        ps.setString(idx++, k.getStatusKamar().name());

        if (k instanceof KamarReguler kr) {
            ps.setInt(idx++, kr.getKapasitasOrang());
            ps.setNull(idx++, Types.DOUBLE);
            ps.setNull(idx++, Types.DOUBLE);
            ps.setNull(idx++, Types.BOOLEAN);
            ps.setDate(idx++, Date.valueOf(kr.getJadwalBersihTerakhir()));
        } else if (k instanceof KamarAC ka) {
            ps.setNull(idx++, Types.INTEGER);
            ps.setDouble(idx++, ka.getDayaPK());
            ps.setDouble(idx++, ka.getSisaKwh());
            ps.setNull(idx++, Types.BOOLEAN);
            ps.setDate(idx++, Date.valueOf(ka.getJadwalBersihTerakhir()));
        } else if (k instanceof KamarVIP kv) {
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.DOUBLE);
            ps.setDouble(idx++, kv.getSisaKwh());
            ps.setBoolean(idx++, kv.isKamarMandiDalam());
            ps.setNull(idx++, Types.DATE);
        }

        if (modeUpdate) {
            ps.setString(idx, k.getKodeKamar());
        }
    }

    private UnitKamar bentukKamar(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_kamar");
        String nomor = rs.getString("nomor_kamar");
        int lantai = rs.getInt("lantai");
        String tipe = rs.getString("tipe_kamar");
        double tarif = rs.getDouble("tarif_bulanan");
        StatusKamar status = StatusKamar.dariTeks(rs.getString("status_kamar"));
        Date tglSql = rs.getDate("jadwal_bersih_terakhir");
        LocalDate tglBersih = (tglSql != null) ? tglSql.toLocalDate() : LocalDate.now();

        return switch (tipe) {
            case "AC" -> new KamarAC(kode, nomor, lantai, tarif, status,
                    rs.getDouble("daya_pk"), rs.getDouble("sisa_kwh"), tglBersih);
            case "VIP" -> new KamarVIP(kode, nomor, lantai, tarif, status,
                    rs.getBoolean("kamar_mandi_dalam"), rs.getDouble("sisa_kwh"));
            default -> new KamarReguler(kode, nomor, lantai, tarif, status,
                    rs.getInt("kapasitas_orang"), tglBersih);
        };
    }
}
