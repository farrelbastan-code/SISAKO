// Dibantu AI untuk memisahkan validasi masukan kamar, penghuni, dan parameter sewa ke lapisan layanan
package layanan;

import eksepsi.DataKostTidakValidException;
import model.*;

public class ValidatorKost {

    /**
     * Memeriksa kelengkapan dan kewajaran data unit kamar sebelum disimpan ke basis data.
     *
     * @param kamar objek unit kamar yang akan divalidasi
     * @throws DataKostTidakValidException apabila terdapat kolom wajib kosong atau bernilai tidak wajar
     */
    public void validasiKamar(UnitKamar kamar) throws DataKostTidakValidException {
        if (kamar == null) {
            throw new DataKostTidakValidException("Kamar", "Data unit kamar tidak boleh kosong.");
        }
        if (kamar.getKodeKamar() == null || kamar.getKodeKamar().isBlank()) {
            throw new DataKostTidakValidException("Kode Kamar", "Kode kamar wajib diisi (contoh: KMR-101).");
        }
        if (kamar.getNomorKamar() == null || kamar.getNomorKamar().isBlank()) {
            throw new DataKostTidakValidException("Nomor Kamar", "Nomor kamar wajib diisi (contoh: A-01).");
        }
        if (kamar.getLantai() < 1 || kamar.getLantai() > 10) {
            throw new DataKostTidakValidException("Lantai", "Lantai harus berada di antara 1 sampai 10.");
        }
        if (kamar.getTarifBulanan() <= 0) {
            throw new DataKostTidakValidException("Tarif Bulanan", "Tarif bulanan harus lebih besar dari Rp 0.");
        }

        if (kamar instanceof KamarReguler kr && kr.getKapasitasOrang() < 1) {
            throw new DataKostTidakValidException("Kapasitas", "Kapasitas kamar reguler minimal 1 orang.");
        } else if (kamar instanceof KamarAC ka) {
            if (ka.getDayaPK() <= 0) {
                throw new DataKostTidakValidException("Daya AC", "Daya AC (PK) harus lebih besar dari 0.");
            }
            if (ka.getSisaKwh() < 0) {
                throw new DataKostTidakValidException("Sisa Token", "Sisa token listrik (kWh) tidak boleh negatif.");
            }
        } else if (kamar instanceof KamarVIP kv && kv.getSisaKwh() < 0) {
            throw new DataKostTidakValidException("Sisa Token", "Sisa token listrik (kWh) tidak boleh negatif.");
        }
    }

    /**
     * Memeriksa keabsahan data identitas penghuni kost.
     */
    public void validasiPenghuni(Penghuni penghuni) throws DataKostTidakValidException {
        if (penghuni == null) {
            throw new DataKostTidakValidException("Penghuni", "Data penghuni tidak boleh kosong.");
        }
        if (penghuni.getNik() == null || !penghuni.getNik().trim().matches("\\d{16}")) {
            throw new DataKostTidakValidException("NIK", "NIK harus terdiri dari tepat 16 digit angka.");
        }
        if (penghuni.getNamaLengkap() == null || penghuni.getNamaLengkap().isBlank()) {
            throw new DataKostTidakValidException("Nama Lengkap", "Nama lengkap penghuni wajib diisi.");
        }
        if (penghuni.getNoTelepon() == null || !penghuni.getNoTelepon().trim().matches("\\d{10,15}")) {
            throw new DataKostTidakValidException("No. Telepon", "Nomor telepon harus berisi 10 sampai 15 digit angka.");
        }
        if (penghuni.getPekerjaan() == null || penghuni.getPekerjaan().isBlank()) {
            throw new DataKostTidakValidException("Pekerjaan", "Status pekerjaan/kuliah penghuni wajib diisi.");
        }
    }

    /**
     * Memeriksa kewajaran durasi sewa dan nominal uang jaminan (deposit).
     */
    public void validasiParameterSewa(int durasiBulan, double biayaDeposit) throws DataKostTidakValidException {
        if (durasiBulan < 1 || durasiBulan > 24) {
            throw new DataKostTidakValidException("Durasi Sewa", "Durasi sewa harus antara 1 sampai 24 bulan.");
        }
        if (biayaDeposit < 0) {
            throw new DataKostTidakValidException("Biaya Deposit", "Biaya deposit tidak boleh bernilai negatif.");
        }
    }
}
