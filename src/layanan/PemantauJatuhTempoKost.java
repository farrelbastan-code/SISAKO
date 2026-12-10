// Dibantu AI untuk membuat thread latar belakang berkala yang aman dihentikan dengan AtomicBoolean
package layanan;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class PemantauJatuhTempoKost implements Runnable {
    private final ManajemenKost manajemenKost;
    private final long jedaMilidetik;
    private final Consumer<String> pelaporStatus;
    private final AtomicBoolean berjalan = new AtomicBoolean(false);
    private Thread threadPemantau;

    public PemantauJatuhTempoKost(ManajemenKost manajemenKost, long jedaMilidetik,
                                  Consumer<String> pelaporStatus) {
        this.manajemenKost = manajemenKost;
        this.jedaMilidetik = jedaMilidetik;
        this.pelaporStatus = pelaporStatus;
    }

    public void mulai() {
        if (berjalan.get()) return;
        berjalan.set(true);
        threadPemantau = new Thread(this, "pemantau-jatuh-tempo-sisako");
        threadPemantau.setDaemon(true);
        threadPemantau.start();
    }

    public void hentikan() {
        berjalan.set(false);
        if (threadPemantau != null) {
            threadPemantau.interrupt();
        }
    }

    @Override
    public void run() {
        while (berjalan.get()) {
            try {
                int jmlTerlambat = manajemenKost.daftarKontrakTerlambat().size();
                int jmlTokenKritis = manajemenKost.daftarKamarTokenKritis().size();
                int jmlSiapHuni = manajemenKost.hitungKamarLayakHuni();

                if (pelaporStatus != null) {
                    pelaporStatus.accept("Pemantau aktif | Kamar siap huni: " + jmlSiapHuni
                            + " | Kontrak lewat tempo: " + jmlTerlambat
                            + " | Token listrik kritis: " + jmlTokenKritis);
                }
                Thread.sleep(jedaMilidetik);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
