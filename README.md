# SISAKO

**Sistem Informasi Sewa dan Administrasi Tempat Kost**

Aplikasi desktop Java berbasis Swing untuk mengelola inventaris unit kamar kost, data penghuni, transaksi kontrak sewa (*check-in*/*check-out*), dan laporan keuangan. Data disimpan di MySQL melalui JDBC dengan pola DAO.

> Status: **Checkpoint 4 selesai** — GUI admin end-to-end (unit kamar, penghuni, transaksi sewa & check-out, 4 kartu KPI), Strategy Pattern untuk denda keterlambatan, ekspor CSV & laporan dengan `SwingWorker`, serta pengujian otomatis JUnit 5. JAR `dist/SISAKO.jar` siap dijalankan (`v1.5`).

---

## 1. Deskripsi

SISAKO dipakai oleh admin/pengelola tempat kost untuk:

* mencatat unit kamar kost beserta tarif dasar per bulan dan status ketersediaan,
* mencatat data penghuni (NIK, nama lengkap, kontak, dan pekerjaan/status),
* memproses transaksi penyewaan kamar (*check-in*) dan penyelesaian sewa (*check-out*),
* mencegah dua kontrak aktif menempati unit kamar yang sama atau menyewakan kamar yang belum siap huni.

Unit kamar dibagi menjadi tiga jenis dengan aturan perhitungan total biaya bulanan yang berbeda:

* **Kamar Reguler** — total biaya/bulan = tarif dasar (fasilitas standar dan kapasitas penghuni).
* **Kamar AC** — total biaya/bulan = tarif dasar + biaya listrik daya AC + biaya perawatan AC.
* **Kamar VIP** — total biaya/bulan = tarif dasar + biaya layanan tambahan + biaya kebersihan rutin.

Pengecekan kelayakan huni memakai interface `LayakHuni`, sehingga seluruh tipe unit kamar (`KamarReguler`, `KamarAC`, `KamarVIP`) dievaluasi secara polimorfik tanpa `instanceof`. Status kamar mengikuti alur `TERSEDIA -> TERISI -> TERSEDIA` (atau `PERBAIKAN`), sedangkan kontrak mengikuti alur `AKTIF -> SELESAI` (atau `DIBATALKAN`).

---

## 2. Fitur

| Fitur | Keterangan | Status |
| :--- | :--- | :--- |
| CRUD unit kamar | Kode, nomor, lantai, tipe Reguler/AC/VIP, tarif dasar, fasilitas, status | **Selesai (CP2)** |
| CRUD penghuni | NIK, nama lengkap, nomor HP, pekerjaan/status | **Selesai (CP2)** |
| Transaksi sewa (Check-In) | Validasi kamar tersedia & layak huni + simpan kontrak dalam satu transaksi | **Selesai (CP2)** |
| Transaksi Check-Out & denda | Hitung denda otomatis sesuai skema aktif, ubah status kontrak & kamar | **Selesai (CP2)** |
| Biaya kamar otomatis | Rumus polimorfik `KamarReguler`, `KamarAC`, dan `KamarVIP` | **Selesai (domain + DAO)** |
| Skema denda keterlambatan | Strategy Pattern: `DendaHarianTetap` vs `DendaProgresif` | **Selesai (CP4)** |
| Pencarian, filter & urut | Cari kode/nama, filter tipe kamar, urutkan status & tarif termurah | **Selesai (CP3)** |
| Pemantau jatuh tempo | *Daemon thread* memantau kontrak lewat tempo & token listrik kritis | **Selesai (CP3)** |
| Ekspor CSV & laporan | Ekspor `rekap_kamar_sisako.csv`, `laporan_keuangan_sisako.txt`, & kwitansi `.txt` | **Selesai (CP3)** |
| Antarmuka GUI v1.5 | Banner modern, 4 kartu KPI real-time, *pill tabs*, dan ikon vektor `Graphics2D` | **Selesai (CP3–CP4)** |

---

## 3. Cara Menjalankan

### Prasyarat

* JDK 17 atau lebih baru
* MySQL 8.x / MariaDB 10.4+ (XAMPP / Laragon)
* Apache NetBeans (dengan pustaka `mysql-connector-j`)
* Git

### Langkah

1. Clone repositori:

```bash
git clone [https://github.com/Farrel-code/SISAKO.git](https://github.com/Farrel-code/SISAKO.git)
cd SISAKO
