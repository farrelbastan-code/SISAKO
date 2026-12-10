// Dibantu AI untuk mengelola koleksi kamar, penghuni, dan kontrak menggunakan List, Map, Comparator, dan lambda
package layanan;

import java.util.*;
import model.*;
import pembanding.UrutStatusLaluNomor;
import transaksi.KontrakSewa;

public class ManajemenKost {
    private final List<UnitKamar> daftarKamar = new ArrayList<>();
    private final Map<String, UnitKamar> indeksKamar = new HashMap<>();

    private final List<Penghuni> daftarPenghuni = new ArrayList<>();
    private final Map<String, Penghuni> indeksPenghuni = new HashMap<>();

    private final List<KontrakSewa> daftarKontrak = new ArrayList<>();

    // --- Manajemen Koleksi Unit Kamar ---

    public void muatUlangKamar(List<UnitKamar> dataBaru) {
        daftarKamar.clear();
        indeksKamar.clear();
        for (UnitKamar k : dataBaru) {
            tambahKamar(k);
        }
    }

    public void tambahKamar(UnitKamar kamar) {
        daftarKamar.add(kamar);
        indeksKamar.put(kamar.getKodeKamar().toUpperCase(), kamar);
    }

    public void perbaruiKamar(UnitKamar kamar) {
        hapusKamar(kamar.getKodeKamar());
        tambahKamar(kamar);
    }

    public void hapusKamar(String kodeKamar) {
        daftarKamar.removeIf(k -> k.getKodeKamar().equalsIgnoreCase(kodeKamar));
        indeksKamar.remove(kodeKamar.toUpperCase());
    }

    public UnitKamar cariKamarByKode(String kodeKamar) {
        if (kodeKamar == null) return null;
        return indeksKamar.get(kodeKamar.toUpperCase());
    }

    public List<UnitKamar> urutKamar(Comparator<UnitKamar> pembanding) {
        List<UnitKamar> salinan = new ArrayList<>(daftarKamar);
        salinan.sort(pembanding);
        return salinan;
    }

    public List<UnitKamar> urutKamarBawaan() {
        return urutKamar(new UrutStatusLaluNomor());
    }

    public List<UnitKamar> cariDanSaringKamar(String kataKunci, String filterTipe) {
        String kata = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        String tipe = (filterTipe == null) ? "Semua" : filterTipe.trim();

        return urutKamarBawaan().stream()
                .filter(k -> tipe.equalsIgnoreCase("Semua") || k.tipeKamar().equalsIgnoreCase(tipe))
                .filter(k -> kata.isEmpty()
                        || k.getKodeKamar().toLowerCase().contains(kata)
                        || k.getNomorKamar().toLowerCase().contains(kata)
                        || k.tipeKamar().toLowerCase().contains(kata)
                        || k.getStatusKamar().getLabel().toLowerCase().contains(kata))
                .toList();
    }

    public List<UnitKamar> daftarKamarTersediaLayak() {
        return urutKamarBawaan().stream()
                .filter(UnitKamar::layakHuni)
                .toList();
    }

    public List<UnitKamar> daftarKamarTokenKritis() {
        List<UnitKamar> kritis = new ArrayList<>();
        for (UnitKamar k : daftarKamar) {
            if (k instanceof MeteranListrikToken meteran && meteran.tokenKritis()) {
                kritis.add(k);
            }
        }
        return kritis;
    }

    public List<UnitKamar> semuaKamar() { return Collections.unmodifiableList(daftarKamar); }
    public int hitungTotalKamar() { return daftarKamar.size(); }

    public int hitungKamarTersedia() {
        return (int) daftarKamar.stream()
                .filter(k -> k.getStatusKamar() == StatusKamar.TERSEDIA).count();
    }

    public int hitungKamarTerisi() {
        return (int) daftarKamar.stream()
                .filter(k -> k.getStatusKamar() == StatusKamar.TERISI).count();
    }

    public int hitungKamarLayakHuni() {
        return (int) daftarKamar.stream().filter(UnitKamar::layakHuni).count();
    }

    // --- Manajemen Koleksi Penghuni ---

    public void muatUlangPenghuni(List<Penghuni> dataBaru) {
        daftarPenghuni.clear();
        indeksPenghuni.clear();
        for (Penghuni p : dataBaru) {
            tambahPenghuni(p);
        }
    }

    public void tambahPenghuni(Penghuni p) {
        daftarPenghuni.add(p);
        indeksPenghuni.put(p.getNik(), p);
    }

    public void perbaruiPenghuni(Penghuni p) {
        hapusPenghuni(p.getNik());
        tambahPenghuni(p);
    }

    public void hapusPenghuni(String nik) {
        daftarPenghuni.removeIf(p -> p.getNik().equals(nik));
        indeksPenghuni.remove(nik);
    }

    public Penghuni cariPenghuniByNik(String nik) {
        return indeksPenghuni.get(nik);
    }

    public List<Penghuni> cariPenghuni(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return Collections.unmodifiableList(daftarPenghuni);
        }
        String kata = kataKunci.trim().toLowerCase();
        return daftarPenghuni.stream()
                .filter(p -> p.getNik().contains(kata)
                        || p.getNamaLengkap().toLowerCase().contains(kata)
                        || p.getPekerjaan().toLowerCase().contains(kata))
                .toList();
    }

    public List<Penghuni> semuaPenghuni() { return Collections.unmodifiableList(daftarPenghuni); }

    // --- Manajemen Koleksi Kontrak Sewa ---

    public void muatUlangKontrak(List<KontrakSewa> dataBaru) {
        daftarKontrak.clear();
        daftarKontrak.addAll(dataBaru);
    }

    public void tambahKontrak(KontrakSewa kontrak) {
        daftarKontrak.add(0, kontrak);
    }

    public List<KontrakSewa> semuaKontrak() { return Collections.unmodifiableList(daftarKontrak); }

    public List<KontrakSewa> daftarKontrakTerlambat() {
        return daftarKontrak.stream()
                .filter(k -> !k.sudahSelesai() && k.terlambat())
                .toList();
    }

    public double hitungTotalPendapatan() {
        double total = 0;
        for (KontrakSewa k : daftarKontrak) {
            total += k.totalTagihan() + k.getDendaDibayar();
        }
        return total;
    }

    public String buatNomorKontrakBerikutnya() {
        int maksNomor = 0;
        for (KontrakSewa k : daftarKontrak) {
            String angka = k.getNomorKontrak().replaceAll("\\D+", "");
            if (!angka.isEmpty()) {
                maksNomor = Math.max(maksNomor, Integer.parseInt(angka));
            }
        }
        return String.format("KTR-%04d", maksNomor + 1);
    }
}
