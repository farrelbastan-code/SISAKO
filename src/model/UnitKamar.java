// Dibantu AI untuk membangun abstract class induk UnitKamar sebagai pusat polimorfisme tarif dan kelayakan
package model;

import java.io.Serializable;

public abstract class UnitKamar implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String kodeKamar;
    protected String nomorKamar;
    protected int lantai;
    protected double tarifBulanan;
    protected StatusKamar statusKamar;

    public UnitKamar(String kodeKamar, String nomorKamar, int lantai,
                     double tarifBulanan, StatusKamar statusKamar) {
        this.kodeKamar = kodeKamar;
        this.nomorKamar = nomorKamar;
        this.lantai = lantai;
        this.tarifBulanan = tarifBulanan;
        this.statusKamar = statusKamar;
    }

    public abstract String tipeKamar();
    public abstract boolean layakHuni();
    public abstract double hitungTotalBiayaBulanan();

    /**
     * Menghasilkan ringkasan informasi kamar secara polimorfik tanpa rantai instanceof.
     *
     * @return baris ringkasan kode, nomor, tipe, total biaya bulanan, dan status kesiapan huni
     */
    public String ringkasanKamar() {
        return String.format("%-8s | %-6s | %-8s | Rp %,.0f | %s",
                kodeKamar, nomorKamar, tipeKamar(), hitungTotalBiayaBulanan(),
                layakHuni() ? "Siap Huni" : "Belum Siap");
    }

    public String getKodeKamar() { return kodeKamar; }
    public String getNomorKamar() { return nomorKamar; }
    public int getLantai() { return lantai; }
    public double getTarifBulanan() { return tarifBulanan; }
    public StatusKamar getStatusKamar() { return statusKamar; }
    public void setStatusKamar(StatusKamar statusKamar) { this.statusKamar = statusKamar; }
}