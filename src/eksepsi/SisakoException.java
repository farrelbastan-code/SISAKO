// Dibantu AI untuk membuat hierarki custom exception SISAKO dengan pesan ramah pengguna awam
package eksepsi;

public class SisakoException extends Exception {
    private static final long serialVersionUID = 1L;

    public SisakoException(String pesan) {
        super(pesan);
    }

    public SisakoException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}