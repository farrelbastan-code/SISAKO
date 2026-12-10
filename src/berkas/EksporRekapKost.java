// Dibantu AI untuk mengimplementasikan ekspor laporan CSV, laporan keuangan TXT, dan kwitansi sewa
package berkas;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import model.UnitKamar;
import transaksi.KontrakSewa;
import transaksi.RincianTagihan;

public class EksporRekapKost {

    /**
     * Mengekspor daftar seluruh unit kamar ke berkas CSV yang aman dibuka di Microsoft Excel.
     *
     * @param namaBerkas jalur berkas tujuan (.csv)
     * @param daftarKamar koleksi kamar yang akan diekspor
     * @throws IOException apabila gagal menulis berkas ke disk
     */
    public void tulisCSVKamar(String namaBerkas, List<UnitKamar> daftarKamar) throws IOException {
        try (PrintWriter out = new PrintWriter(
                new BufferedWriter(new FileWriter(namaBerkas, StandardCharsets.UTF_8)))) {
            out.println("Kode,Nomor,Lantai,Tipe,TotalBiayaBulanan,Status,LayakHuni");
            for (UnitKamar k : daftarKamar) {
                out.printf("%s,%s,%d,%s,%.0f,%s,%s%n",
                        amanCSV(k.getKodeKamar()),
                        amanCSV(k.getNomorKamar()),
                        k.getLantai(),
                        amanCSV(k.tipeKamar()),
                        k.hitungTotalBiayaBulanan(),
                        amanCSV(k.getStatusKamar().getLabel()),
                        k.layakHuni() ? "Ya" : "Tidak");
            }
        }
    }

    /**
     * Mencetak laporan rekapitulasi operasional kamar dan pendapatan sewa ke berkas teks (.txt).
     */
    public void tulisLaporanKeuangan(String namaBerkas, List<UnitKamar> daftarKamar,
                                     List<KontrakSewa> daftarKontrak) throws IOException {
        try (PrintWriter out = new PrintWriter(
                new BufferedWriter(new FileWriter(namaBerkas, StandardCharsets.UTF_8)))) {
            out.println("==========================================================================");
            out.println("          LAPORAN REKAPITULASI OPERASIONAL & SEWA KOST (SISAKO)           ");
            out.println("          Tanggal Cetak: " + LocalDate.now());
            out.println("==========================================================================");
            out.printf("%-10s %-8s %-10s %-16s %-12s %-10s%n",
                    "KODE", "NOMOR", "TIPE", "BIAYA/BULAN", "STATUS", "KELAYAKAN");
            out.println("-".repeat(74));
            for (UnitKamar k : daftarKamar) {
                out.printf("%-10s %-8s %-10s Rp %-13.0f %-12s %-10s%n",
                        k.getKodeKamar(), k.getNomorKamar(), k.tipeKamar(),
                        k.hitungTotalBiayaBulanan(), k.getStatusKamar().getLabel(),
                        k.layakHuni() ? "Siap Huni" : "Belum Siap");
            }
            out.println("-".repeat(74));
            double totalPendapatan = 0;
            for (KontrakSewa c : daftarKontrak) {
                totalPendapatan += c.totalTagihan() + c.getDendaDibayar();
            }
            out.printf("Total Unit Kamar         : %d unit%n", daftarKamar.size());
            out.printf("Total Kontrak Tercatat   : %d kontrak%n", daftarKontrak.size());
            out.printf("Total Pendapatan + Denda : Rp %,.0f%n", totalPendapatan);
        }
    }

    /**
     * Mencetak bukti kwitansi transaksi kontrak sewa individual ke berkas teks.
     */
    public void cetakKwitansiKontrak(String namaBerkas, KontrakSewa kontrak) throws IOException {
        try (PrintWriter out = new PrintWriter(
                new BufferedWriter(new FileWriter(namaBerkas, StandardCharsets.UTF_8)))) {
            out.println("***************** KWITANSI SEWA KOST SISAKO *****************");
            out.println("No. Kontrak   : " + kontrak.getNomorKontrak());
            out.println("Penghuni      : " + kontrak.getPenghuni().getNamaLengkap()
                    + " (NIK: " + kontrak.getPenghuni().getNik() + ")");
            out.println("No. Telepon   : " + kontrak.getPenghuni().getNoTelepon());
            out.println("Periode Sewa  : " + kontrak.getTanggalMulai()
                    + " s.d. " + kontrak.getTanggalJatuhTempo());
            for (RincianTagihan r : kontrak.getDaftarRincian()) {
                out.printf("Unit Kamar    : %s — Tipe %s (%d bulan)%n",
                        r.getKamar().getNomorKamar(), r.getKamar().tipeKamar(), r.getDurasiBulan());
                out.printf("Tarif Bulanan : Rp %,.0f%n", r.getKamar().hitungTotalBiayaBulanan());
                out.printf("Deposit       : Rp %,.0f%n", r.getBiayaDeposit());
            }
            out.printf("Total Tagihan : Rp %,.0f%n", kontrak.totalTagihan());
            out.printf("Denda         : Rp %,.0f%n", kontrak.getDendaDibayar());
            out.println("Status        : " + (kontrak.sudahSelesai() ? "SELESAI (CHECK-OUT)" : "AKTIF"));
            out.println("*************************************************************");
        }
    }

    private String amanCSV(String teks) {
        if (teks == null) return "";
        if (teks.contains(",") || teks.contains("\"")) {
            return "\"" + teks.replace("\"", "\"\"") + "\"";
        }
        return teks;
    }
}
