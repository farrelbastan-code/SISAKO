// Dibantu AI untuk mengimplementasikan layanan transaksi Check-In dan Check-Out dengan pola fail-fast
package layanan;

import basisdata.KamarDAO;
import basisdata.KontrakSewaDAO;
import basisdata.PenghuniDAO;
import eksepsi.*;
import java.time.LocalDate;
import model.*;
import pola.SkemaDendaKost;
import transaksi.KontrakSewa;
import transaksi.RincianTagihan;

public class LayananSewaKost {
    private final KamarDAO kamarDAO;
    private final PenghuniDAO penghuniDAO;
    private final KontrakSewaDAO kontrakDAO;
    private final ManajemenKost manajemenKost;
    private final ValidatorKost validator;

    public LayananSewaKost(KamarDAO kamarDAO, PenghuniDAO penghuniDAO,
                           KontrakSewaDAO kontrakDAO, ManajemenKost manajemenKost) {
        this.kamarDAO = kamarDAO;
        this.penghuniDAO = penghuniDAO;
        this.kontrakDAO = kontrakDAO;
        this.manajemenKost = manajemenKost;
        this.validator = new ValidatorKost();
    }

    /**
     * Memproses transaksi penyewaan kamar baru (Check-In) dan otomatis mengubah status kamar menjadi TERISI.
     * Seluruh aturan bisnis diperiksa terlebih dahulu sebelum menyimpan perubahan ke basis data.
     *
     * @param penghuni identitas penyewa kamar
     * @param pengelola admin atau pengelola yang menyetujui kontrak
     * @param kamar unit kamar yang akan disewa
     * @param durasiBulan lama sewa dalam satuan bulan
     * @param biayaDeposit nominal uang jaminan keamanan kamar
     * @return objek KontrakSewa yang telah tersimpan ke basis data
     * @throws SisakoException apabila masukan tidak valid, kamar tidak siap huni, atau kuota penghuni penuh
     */
    public KontrakSewa prosesCheckIn(Penghuni penghuni, PengelolaKost pengelola,
                                     UnitKamar kamar, int durasiBulan, double biayaDeposit)
            throws SisakoException {

        validator.validasiPenghuni(penghuni);
        validator.validasiParameterSewa(durasiBulan, biayaDeposit);

        if (kamar == null) {
            throw new DataKostTidakValidException("Unit Kamar", "Pilih unit kamar yang akan disewakan.");
        }
        if (!kamar.getStatusKamar().bolehDisewa()) {
            throw new KamarTidakTersediaException(kamar.getKodeKamar(),
                    "Status kamar saat ini adalah " + kamar.getStatusKamar().getLabel() + ".");
        }
        if (!kamar.layakHuni()) {
            throw new KamarTidakTersediaException(kamar.getKodeKamar(),
                    "Kamar belum memenuhi syarat kelayakan huni (periksa sisa token listrik atau jadwal kebersihan).");
        }
        if (hitungKontrakAktifPenghuni(penghuni.getNik()) >= Penghuni.MAKS_KAMAR_AKTIF) {
            throw new BatasSewaPenghuniException(penghuni.getNamaLengkap(), Penghuni.MAKS_KAMAR_AKTIF);
        }

        // Simpan data penghuni apabila belum terdaftar di database
        if (penghuniDAO.cariNik(penghuni.getNik()) == null) {
            penghuniDAO.simpan(penghuni);
            manajemenKost.tambahPenghuni(penghuni);
        }

        String nomorKontrak = manajemenKost.buatNomorKontrakBerikutnya();
        KontrakSewa kontrak = new KontrakSewa(nomorKontrak, penghuni, pengelola, LocalDate.now(), durasiBulan);
        kontrak.tambahRincian(kamar, durasiBulan, biayaDeposit);

        // Ubah keadaan data lain: status kamar berubah menjadi TERISI
        kamar.setStatusKamar(StatusKamar.TERISI);

        kontrakDAO.simpan(kontrak);
        kamarDAO.perbarui(kamar);

        manajemenKost.tambahKontrak(kontrak);
        manajemenKost.perbaruiKamar(kamar);
        return kontrak;
    }

    /**
     * Menyelesaikan kontrak sewa aktif (Check-Out), menghitung denda keterlambatan memakai Strategy,
     * dan mengembalikan status unit kamar menjadi TERSEDIA.
     *
     * @param kontrak objek kontrak sewa yang akan ditutup
     * @param tanggalKeluar tanggal penghuni menyerahkan kunci kamar
     * @param skemaDenda strategi perhitungan denda keterlambatan yang diterapkan
     * @return objek KontrakSewa yang telah diperbarui status selesainya
     * @throws SisakoException apabila kontrak sudah pernah ditutup atau terjadi gangguan basis data
     */
    public KontrakSewa prosesCheckOut(KontrakSewa kontrak, LocalDate tanggalKeluar,
                                      SkemaDendaKost skemaDenda) throws SisakoException {
        if (kontrak == null) {
            throw new DataKostTidakValidException("Kontrak", "Pilih transaksi kontrak yang akan di-check-out.");
        }
        LocalDate tgl = (tanggalKeluar != null) ? tanggalKeluar : LocalDate.now();
        kontrak.selesaikanKontrak(tgl, skemaDenda);
        kontrakDAO.perbaruiSelesai(kontrak);

        // Kembalikan status unit kamar menjadi TERSEDIA
        for (RincianTagihan rincian : kontrak.getDaftarRincian()) {
            UnitKamar kamar = rincian.getKamar();
            kamar.setStatusKamar(StatusKamar.TERSEDIA);
            kamarDAO.perbarui(kamar);
            manajemenKost.perbaruiKamar(kamar);
        }
        return kontrak;
    }

    public int hitungKontrakAktifPenghuni(String nik) {
        int aktif = 0;
        for (KontrakSewa k : manajemenKost.semuaKontrak()) {
            if (!k.sudahSelesai() && k.getPenghuni().getNik().equals(nik)) {
                aktif++;
            }
        }
        return aktif;
    }
}
