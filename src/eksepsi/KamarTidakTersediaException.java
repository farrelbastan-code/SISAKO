// Dibantu AI untuk membuat eksepsi kamar tidak tersedia atau belum layak huni
package eksepsi;

public class KamarTidakTersediaException extends SisakoException {
    private static final long serialVersionUID = 1L;

    public KamarTidakTersediaException(String kodeKamar, String alasan) {
        super("Kamar " + kodeKamar + " tidak dapat disewa saat ini. " + alasan);
    }
}