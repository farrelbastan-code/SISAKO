// Dibantu AI untuk membuat kelas domain PengelolaKost sebagai pihak penyetuju kontrak
package model;

public class PengelolaKost {
    private final String idPengelola;
    private final String namaPengelola;

    public PengelolaKost(String idPengelola, String namaPengelola) {
        this.idPengelola = idPengelola;
        this.namaPengelola = namaPengelola;
    }

    public String getIdPengelola() { return idPengelola; }
    public String getNamaPengelola() { return namaPengelola; }
}