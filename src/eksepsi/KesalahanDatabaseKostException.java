// Dibantu AI untuk membungkus SQLException agar lapisan atas bebas dari import JDBC
package eksepsi;

public class KesalahanDatabaseKostException extends SisakoException {
    private static final long serialVersionUID = 1L;

    public KesalahanDatabaseKostException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}