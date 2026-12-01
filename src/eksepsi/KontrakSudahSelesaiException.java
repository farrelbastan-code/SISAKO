// Dibantu AI untuk mencegah penutupan kontrak sewa dua kali
package eksepsi;

import java.time.LocalDate;

public class KontrakSudahSelesaiException extends SisakoException {
    private static final long serialVersionUID = 1L;

    public KontrakSudahSelesaiException(String nomorKontrak, LocalDate tanggalSelesai) {
        super("Kontrak " + nomorKontrak + " sudah ditutup pada tanggal " + tanggalSelesai + ".");
    }
}