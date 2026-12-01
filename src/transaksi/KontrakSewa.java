
package transaksi;

import eksepsi.KontrakSudahSelesaiException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Penghuni;
import model.PengelolaKost;
import model.UnitKamar;
import pola.SkemaDendaKost;

public class KontrakSewa {
    private final String nomorKontrak;
    private final LocalDate tanggalMulai;
    private final LocalDate tanggalJatuhTempo;
    private LocalDate tanggalSelesai;
    private double dendaDibayar;

    // ASOSIASI: Penghuni dan PengelolaKost berdiri mandiri di luar kontrak
    private final Penghuni penghuni;
    private final PengelolaKost pengelola;

    // KOMPOSISI: RincianTagihan dibuat di dalam KontrakSewa dan ikut lenyap bersamanya
    private final List<RincianTagihan> daftarRincian = new ArrayList<>();

    public KontrakSewa(String nomorKontrak, Penghuni penghuni, PengelolaKost pengelola,
                       LocalDate tanggalMulai, int durasiBulan) {
        this.nomorKontrak = nomorKontrak;
        this.penghuni = penghuni;
        this.pengelola = pengelola;
        this.tanggalMulai = tanggalMulai;
        this.tanggalJatuhTempo = tanggalMulai.plusMonths(durasiBulan);
    }

    public void tambahRincian(UnitKamar kamar, int durasiBulan, double biayaDeposit) {
        daftarRincian.add(new RincianTagihan(kamar, durasiBulan, biayaDeposit));
    }

    /**
     * Menghitung selisih hari keterlambatan dari tanggal jatuh tempo kontrak.
     *
     * @return jumlah hari terlambat, atau 0 apabila belum melewati tenggat
     */
    public long hitungHariTerlambat() {
        LocalDate acuan = (tanggalSelesai != null) ? tanggalSelesai : LocalDate.now();
        if (!acuan.isAfter(tanggalJatuhTempo)) return 0L;
        return ChronoUnit.DAYS.between(tanggalJatuhTempo, acuan);
    }

    /**
     * Menghitung denda keterlambatan berdasarkan strategi denda yang dipilih pengelola.
     *
     * @param skema implementasi Strategy perhitungan denda
     * @return nominal denda dalam Rupiah
     */
    public double hitungDenda(SkemaDendaKost skema) {
        return skema.hitung(hitungHariTerlambat());
    }

    /**
     * Menutup kontrak sewa saat penghuni melakukan check-out dan mencatat denda akhir.
     *
     * @param tanggalKeluar tanggal pengosongan kamar
     * @param skema strategi perhitungan denda yang berlaku
     * @throws KontrakSudahSelesaiException bila kontrak sudah pernah ditutup sebelumnya
     */
    public void selesaikanKontrak(LocalDate tanggalKeluar, SkemaDendaKost skema)
            throws KontrakSudahSelesaiException {
        if (this.tanggalSelesai != null) {
            throw new KontrakSudahSelesaiException(nomorKontrak, this.tanggalSelesai);
        }
        this.tanggalSelesai = tanggalKeluar;
        this.dendaDibayar = hitungDenda(skema);
    }

    public void pulihkanStatusSelesai(LocalDate tanggalSelesai, double dendaDibayar) {
        this.tanggalSelesai = tanggalSelesai;
        this.dendaDibayar = dendaDibayar;
    }

    public boolean sudahSelesai() { return tanggalSelesai != null; }
    public boolean terlambat() { return hitungHariTerlambat() > 0; }

    public double totalTagihan() {
        double total = 0;
        for (RincianTagihan r : daftarRincian) {
            total += r.subtotal();
        }
        return total;
    }

    public String getNomorKontrak() { return nomorKontrak; }
    public Penghuni getPenghuni() { return penghuni; }
    public PengelolaKost getPengelola() { return pengelola; }
    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public LocalDate getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public double getDendaDibayar() { return dendaDibayar; }
    public List<RincianTagihan> getDaftarRincian() { return Collections.unmodifiableList(daftarRincian); }
}