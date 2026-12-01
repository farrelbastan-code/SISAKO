// Dibantu AI untuk membuat kelas domain Penghuni dengan batas kuota kamar aktif
package model;

public class Penghuni {
    public static final int MAKS_KAMAR_AKTIF = 2;
    private final String nik;
    private final String namaLengkap;
    private final String noTelepon;
    private final String pekerjaan;

    public Penghuni(String nik, String namaLengkap, String noTelepon, String pekerjaan) {
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.noTelepon = noTelepon;
        this.pekerjaan = pekerjaan;
    }

    public String getNik() { return nik; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getNoTelepon() { return noTelepon; }
    public String getPekerjaan() { return pekerjaan; }
}