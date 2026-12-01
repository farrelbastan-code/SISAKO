// Dibantu AI untuk menerapkan relasi Agregasi pada GedungKost yang menampung daftar UnitKamar
package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GedungKost {
    private final String kodeGedung;
    private final String namaGedung;
    // AGREGASI: UnitKamar dibuat di luar dan tetap ada walaupun objek GedungKost dihapus
    private final List<UnitKamar> daftarKamar = new ArrayList<>();

    public GedungKost(String kodeGedung, String namaGedung) {
        this.kodeGedung = kodeGedung;
        this.namaGedung = namaGedung;
    }

    public void tambahKamar(UnitKamar kamar) { daftarKamar.add(kamar); }
    public List<UnitKamar> getDaftarKamar() { return Collections.unmodifiableList(daftarKamar); }
    public String getKodeGedung() { return kodeGedung; }
    public String getNamaGedung() { return namaGedung; }
}