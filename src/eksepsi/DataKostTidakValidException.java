// Dibantu AI untuk membuat eksepsi validasi masukan form dengan nama kolom bermasalah
package eksepsi;

public class DataKostTidakValidException extends SisakoException {
    private static final long serialVersionUID = 1L;
    private final String namaKolom;

    public DataKostTidakValidException(String namaKolom, String pesan) {
        super(pesan);
        this.namaKolom = namaKolom;
    }

    public String getNamaKolom() { return namaKolom; }
}