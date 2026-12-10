// Dibantu AI untuk membuat Controller MVC KontrolKost yang bersih dari ketergantungan komponen Swing
package gui;

import basisdata.KamarDAO;
import basisdata.KontrakSewaDAO;
import basisdata.PenghuniDAO;
import berkas.EksporRekapKost;
import eksepsi.KesalahanDatabaseKostException;
import eksepsi.SisakoException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import layanan.LayananSewaKost;
import layanan.ManajemenKost;
import layanan.ValidatorKost;
import model.PengelolaKost;
import model.Penghuni;
import model.StatusKamar;
import model.UnitKamar;
import pembanding.UrutStatusLaluNomor;
import pembanding.UrutTarifTermurah;
import pola.PengamatDataKost;
import pola.SkemaDendaKost;
import transaksi.KontrakSewa;
import transaksi.RincianTagihan;

public class KontrolKost {
    private final KamarDAO kamarDAO;
    private final PenghuniDAO penghuniDAO;
    private final KontrakSewaDAO kontrakDAO;
    private final ManajemenKost manajemenKost;
    private final LayananSewaKost layananSewa;
    private final ValidatorKost validator = new ValidatorKost();
    private final EksporRekapKost pengekspor = new EksporRekapKost();
    private final List<PengamatDataKost> daftarPengamat = new ArrayList<>();

    public KontrolKost(KamarDAO kamarDAO, PenghuniDAO penghuniDAO, KontrakSewaDAO kontrakDAO,
                       ManajemenKost manajemenKost, LayananSewaKost layananSewa) {
        this.kamarDAO = kamarDAO;
        this.penghuniDAO = penghuniDAO;
        this.kontrakDAO = kontrakDAO;
        this.manajemenKost = manajemenKost;
        this.layananSewa = layananSewa;
    }

    public void tambahPengamat(PengamatDataKost pengamat) {
        daftarPengamat.add(pengamat);
    }

    private void beritahuPengamat() {
        for (PengamatDataKost p : daftarPengamat) {
            p.saatDataBerubah();
        }
    }

    public void muatSemuaDariDatabase() throws KesalahanDatabaseKostException {
        manajemenKost.muatUlangKamar(kamarDAO.semua());
        manajemenKost.muatUlangPenghuni(penghuniDAO.semua());
        manajemenKost.muatUlangKontrak(kontrakDAO.semua());
    }

    // --- CRUD Unit Kamar ---

    public void tambahKamar(UnitKamar kamar) throws SisakoException {
        validator.validasiKamar(kamar);
        if (manajemenKost.cariKamarByKode(kamar.getKodeKamar()) != null) {
            throw new SisakoException("Kode kamar " + kamar.getKodeKamar() + " sudah terdaftar di sistem.");
        }
        kamarDAO.simpan(kamar);
        manajemenKost.tambahKamar(kamar);
        beritahuPengamat();
    }

    public void perbaruiKamar(UnitKamar kamar) throws SisakoException {
        validator.validasiKamar(kamar);
        kamarDAO.perbarui(kamar);
        manajemenKost.perbaruiKamar(kamar);
        beritahuPengamat();
    }

    public void hapusKamar(UnitKamar kamar) throws KesalahanDatabaseKostException {
        kamarDAO.hapus(kamar.getKodeKamar());
        manajemenKost.hapusKamar(kamar.getKodeKamar());
        beritahuPengamat();
    }

    public List<UnitKamar> daftarKamarTampil(String kataKunci, String filterTipe, boolean urutTermurah) {
        List<UnitKamar> hasil = new ArrayList<>(manajemenKost.cariDanSaringKamar(kataKunci, filterTipe));
        Comparator<UnitKamar> pembanding = urutTermurah ? new UrutTarifTermurah() : new UrutStatusLaluNomor();
        hasil.sort(pembanding);
        return hasil;
    }

    // --- CRUD Penghuni ---

    public void tambahPenghuni(Penghuni penghuni) throws SisakoException {
        validator.validasiPenghuni(penghuni);
        if (manajemenKost.cariPenghuniByNik(penghuni.getNik()) != null) {
            throw new SisakoException("Penghuni dengan NIK " + penghuni.getNik() + " sudah terdaftar.");
        }
        penghuniDAO.simpan(penghuni);
        manajemenKost.tambahPenghuni(penghuni);
        beritahuPengamat();
    }

    public void perbaruiPenghuni(Penghuni penghuni) throws SisakoException {
        validator.validasiPenghuni(penghuni);
        penghuniDAO.perbarui(penghuni);
        manajemenKost.perbaruiPenghuni(penghuni);
        beritahuPengamat();
    }

    public void hapusPenghuni(Penghuni penghuni) throws KesalahanDatabaseKostException {
        penghuniDAO.hapus(penghuni.getNik());
        manajemenKost.hapusPenghuni(penghuni.getNik());
        beritahuPengamat();
    }

    public List<Penghuni> daftarPenghuniTampil(String kataKunci) {
        return manajemenKost.cariPenghuni(kataKunci);
    }

    // --- Transaksi Check-In, Check-Out, & Riwayat Kontrak ---

    public KontrakSewa prosesCheckIn(Penghuni penghuni, UnitKamar kamar, int durasiBulan, double deposit)
            throws SisakoException {
        PengelolaKost admin = new PengelolaKost("ADM-01", "Admin Pengelola");
        KontrakSewa kontrak = layananSewa.prosesCheckIn(penghuni, admin, kamar, durasiBulan, deposit);
        beritahuPengamat();
        return kontrak;
    }

    public KontrakSewa prosesCheckOut(KontrakSewa kontrak, SkemaDendaKost skemaDenda)
            throws SisakoException {
        KontrakSewa hasil = layananSewa.prosesCheckOut(kontrak, LocalDate.now(), skemaDenda);
        beritahuPengamat();
        return hasil;
    }

    public void hapusKontrak(KontrakSewa kontrak) throws KesalahanDatabaseKostException {
        kontrakDAO.hapus(kontrak.getNomorKontrak());
        if (!kontrak.sudahSelesai()) {
            for (RincianTagihan r : kontrak.getDaftarRincian()) {
                UnitKamar k = r.getKamar();
                k.setStatusKamar(StatusKamar.TERSEDIA);
                kamarDAO.perbarui(k);
                manajemenKost.perbaruiKamar(k);
            }
        }
        manajemenKost.muatUlangKontrak(kontrakDAO.semua());
        beritahuPengamat();
    }

    public List<KontrakSewa> daftarKontrakTampil() {
        return manajemenKost.semuaKontrak();
    }

    public List<Penghuni> semuaPenghuni() { return manajemenKost.semuaPenghuni(); }
    public List<UnitKamar> kamarSiapSewa() { return manajemenKost.daftarKamarTersediaLayak(); }

    // --- Ekspor Berkas & Statistik KPI ---

    public void eksporRekapDanLaporan(String berkasCSV, String berkasLaporan) throws IOException {
        pengekspor.tulisCSVKamar(berkasCSV, manajemenKost.urutKamarBawaan());
        pengekspor.tulisLaporanKeuangan(berkasLaporan, manajemenKost.urutKamarBawaan(), manajemenKost.semuaKontrak());
    }

    public void cetakKwitansi(String berkasKwitansi, KontrakSewa kontrak) throws IOException {
        pengekspor.cetakKwitansiKontrak(berkasKwitansi, kontrak);
    }

    public int totalKamar() { return manajemenKost.hitungTotalKamar(); }
    public int kamarTersedia() { return manajemenKost.hitungKamarTersedia(); }
    public int kamarTerisi() { return manajemenKost.hitungKamarTerisi(); }
    public double totalPendapatan() { return manajemenKost.hitungTotalPendapatan(); }
}
