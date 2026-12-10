// Dibantu AI untuk mengimplementasikan KontrakSewaDAOMySQL dengan relasi ke tabel penghuni dan kamar
package basisdata;

import eksepsi.KesalahanDatabaseKostException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.PengelolaKost;
import model.Penghuni;
import model.UnitKamar;
import transaksi.KontrakSewa;
import transaksi.RincianTagihan;

public class KontrakSewaDAOMySQL implements KontrakSewaDAO {
    private final PenghuniDAO penghuniDAO = new PenghuniDAOMySQL();
    private final KamarDAO kamarDAO = new KamarDAOMySQL();

    private Connection koneksi() throws SQLException {
        return KoneksiKostDB.getInstance().getKoneksi();
    }

    @Override
    public void simpan(KontrakSewa kontrak) throws KesalahanDatabaseKostException {
        if (kontrak.getDaftarRincian().isEmpty()) {
            throw new KesalahanDatabaseKostException("Kontrak sewa tidak memiliki rincian kamar.", null);
        }
        RincianTagihan rincian = kontrak.getDaftarRincian().get(0);
        String sql = "INSERT INTO kontrak_sewa (nomor_kontrak, nik_penghuni, kode_kamar, tanggal_mulai, "
                   + "tanggal_jatuh_tempo, tanggal_selesai, durasi_bulan, biaya_deposit, total_tagihan, denda_dibayar) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, kontrak.getNomorKontrak());
            ps.setString(2, kontrak.getPenghuni().getNik());
            ps.setString(3, rincian.getKamar().getKodeKamar());
            ps.setDate(4, Date.valueOf(kontrak.getTanggalMulai()));
            ps.setDate(5, Date.valueOf(kontrak.getTanggalJatuhTempo()));
            if (kontrak.getTanggalSelesai() != null) {
                ps.setDate(6, Date.valueOf(kontrak.getTanggalSelesai()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            ps.setInt(7, rincian.getDurasiBulan());
            ps.setDouble(8, rincian.getBiayaDeposit());
            ps.setDouble(9, kontrak.totalTagihan());
            ps.setDouble(10, kontrak.getDendaDibayar());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException(
                    "Gagal menyimpan transaksi kontrak " + kontrak.getNomorKontrak() + ".", e);
        }
    }

    @Override
    public void perbaruiSelesai(KontrakSewa kontrak) throws KesalahanDatabaseKostException {
        String sql = "UPDATE kontrak_sewa SET tanggal_selesai=?, denda_dibayar=? WHERE nomor_kontrak=?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(kontrak.getTanggalSelesai()));
            ps.setDouble(2, kontrak.getDendaDibayar());
            ps.setString(3, kontrak.getNomorKontrak());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException(
                    "Gagal memperbarui status selesai kontrak " + kontrak.getNomorKontrak() + ".", e);
        }
    }

    @Override
    public void hapus(String nomorKontrak) throws KesalahanDatabaseKostException {
        String sql = "DELETE FROM kontrak_sewa WHERE nomor_kontrak = ?";
        try (PreparedStatement ps = koneksi().prepareStatement(sql)) {
            ps.setString(1, nomorKontrak);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal menghapus kontrak " + nomorKontrak + ".", e);
        }
    }

    @Override
    public List<KontrakSewa> semua() throws KesalahanDatabaseKostException {
        String sql = "SELECT * FROM kontrak_sewa ORDER BY nomor_kontrak DESC";
        List<KontrakSewa> hasil = new ArrayList<>();
        PengelolaKost adminDefault = new PengelolaKost("ADM-01", "Admin Kost");

        try (PreparedStatement ps = koneksi().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String noKontrak = rs.getString("nomor_kontrak");
                String nik = rs.getString("nik_penghuni");
                String kodeKamar = rs.getString("kode_kamar");
                LocalDate tglMulai = rs.getDate("tanggal_mulai").toLocalDate();
                int durasi = rs.getInt("durasi_bulan");
                double deposit = rs.getDouble("biaya_deposit");
                Date tglSelesaiSql = rs.getDate("tanggal_selesai");
                double denda = rs.getDouble("denda_dibayar");

                Penghuni penghuni = penghuniDAO.cariNik(nik);
                UnitKamar kamar = kamarDAO.cariKode(kodeKamar);
                if (penghuni != null && kamar != null) {
                    KontrakSewa kontrak = new KontrakSewa(noKontrak, penghuni, adminDefault, tglMulai, durasi);
                    kontrak.tambahRincian(kamar, durasi, deposit);
                    if (tglSelesaiSql != null) {
                        kontrak.pulihkanStatusSelesai(tglSelesaiSql.toLocalDate(), denda);
                    }
                    hasil.add(kontrak);
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new KesalahanDatabaseKostException("Gagal memuat data transaksi kontrak sewa.", e);
        }
    }
}
