// Dibantu AI untuk membuat eksepsi batas maksimal kamar aktif per penghuni
package eksepsi;

public class BatasSewaPenghuniException extends SisakoException {
    private static final long serialVersionUID = 1L;

    public BatasSewaPenghuniException(String namaPenghuni, int batasMaks) {
        super("Penghuni " + namaPenghuni + " sudah mencapai batas maksimal sewa (" + batasMaks + " kamar).");
    }
}