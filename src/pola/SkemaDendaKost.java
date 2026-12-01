// menerapkan Strategy Pattern pada kebijakan perhitungan denda keterlambatan kost
// Alasan pemilihan pattern Strategy:
// Pattern Strategy memisahkan algoritma perhitungan denda keterlambatan dari kelas transaksi KontrakSewa sehingga kebijakan tarif dapat ditukar saat runtime.
// Pemisahan ini membuat kode mematuhi Open/Closed Principle karena penambahan aturan denda baru tidak perlu memodifikasi logika kontrak maupun antarmuka pengguna.
// Selain itu, setiap skema denda dapat diuji secara terisolasi menggunakan JUnit untuk memastikan akurasi perhitungan nilai batas.
//
// Dua kemungkinan nyata yang membuat pola ini perlu:
// 1. Pemilik kost memberlakukan denda harian tetap Rp 15.000/hari untuk penghuni lama, namun menerapkan denda progresif bertingkat bagi penghuni yang menunggak lebih dari 5 hari.
// 2. Pada masa promo awal semester mahasiswa baru, pengelola kost memberikan kebijakan bebas denda atau tarif denda khusus tanpa mengubah struktur database maupun kode transaksi.
package pola;

public interface SkemaDendaKost {
    double hitung(long hariTerlambat);
    String namaSkema();
}