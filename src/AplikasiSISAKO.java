import eksepsi.KontrakSudahSelesaiException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import koleksi.AntreanBooking;
import model.*;
import pembanding.UrutStatusLaluNomor;
import pola.DendaHarianTetap;
import pola.DendaProgresif;
import transaksi.KontrakSewa;

public class AplikasiSISAKO {
    public static void main(String[] args) {
        // 1. Uji Polimorfisme & Interface Kemampuan
        List<UnitKamar> daftarKamar = new ArrayList<>();
        daftarKamar.add(new KamarReguler("KMR-101", "A-01", 1, 750_000, StatusKamar.TERSEDIA, 1, LocalDate.now()));
        daftarKamar.add(new KamarAC("KMR-202", "B-02", 2, 1_250_000, StatusKamar.TERSEDIA, 1.0, 4.5, LocalDate.now()));
        daftarKamar.add(new KamarVIP("KMR-301", "V-01", 3, 1_800_000, StatusKamar.TERSEDIA, true, 60.0));

        // 2. Uji Comparator Berlapis (Siap huni tampil paling atas)
        daftarKamar.sort(new UrutStatusLaluNomor());
        System.out.println("=== DAFTAR UNIT KAMAR (TERURUT STATUS & NOMOR) ===");
        for (UnitKamar k : daftarKamar) {
            System.out.println(k.ringkasanKamar());
        }

        // 3. Uji Generic Bounded AntreanBooking
        AntreanBooking<KamarVIP> antreanVip = new AntreanBooking<>(3);
        antreanVip.tambah((KamarVIP) daftarKamar.get(1));
        System.out.println("\nJumlah antrean khusus VIP: " + antreanVip.ukuran());

        // 4. Uji Relasi KontrakSewa, Strategy Denda, dan Custom Exception
        Penghuni p = new Penghuni("1271012106070001", "Budi Santoso", "081234567890", "Mahasiswa");
        PengelolaKost admin = new PengelolaKost("ADM-01", "Admin Kost");
        KontrakSewa kontrak = new KontrakSewa("KTR-0001", p, admin, LocalDate.now().minusDays(37), 1);
        kontrak.tambahRincian(daftarKamar.get(0), 1, 200_000);

        System.out.printf("Total Tagihan Kontrak : Rp %,.0f%n", kontrak.totalTagihan());
        System.out.printf("Denda Harian Tetap    : Rp %,.0f%n", kontrak.hitungDenda(new DendaHarianTetap()));
        System.out.printf("Denda Progresif       : Rp %,.0f%n", kontrak.hitungDenda(new DendaProgresif()));

        try {
            kontrak.selesaikanKontrak(LocalDate.now(), new DendaProgresif());
            kontrak.selesaikanKontrak(LocalDate.now(), new DendaProgresif()); // sengaja diulang untuk uji eksepsi
        } catch (KontrakSudahSelesaiException ex) {
            System.out.println("Eksepsi tertangkap dengan baik: " + ex.getMessage());
        }
    }
}