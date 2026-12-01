# SISAKO — Sistem Informasi Sewa dan Administrasi Tempat Kost

Aplikasi desktop berbasis Java Swing dan MySQL untuk mengelola inventaris unit kamar kost (Reguler, AC, VIP), data penghuni, transaksi check-in/check-out, perhitungan denda keterlambatan, serta ekspor laporan keuangan.

## Teknologi yang Digunakan
- **Bahasa:** Java (JDK 17+)
- **Antarmuka:** Java Swing (MVC tanpa GUI Builder)
- **Basis Data:** MySQL via JDBC (`PreparedStatement` & pola DAO)
- **Pengujian:** JUnit 5

## Struktur Paket Utama
- `model` — Abstract class `UnitKamar`, turunan (`KamarReguler`, `KamarAC`, `KamarVIP`), interface kemampuan, `Penghuni`, `PengelolaKost`, dan `GedungKost`
- `transaksi` — `KontrakSewa` dan `RincianTagihan` (relasi Asosiasi & Komposisi)
- `pola` — Implementasi Design Pattern (`Strategy` denda & `Observer` pembaruan data)
- `koleksi` & `pembanding` — Generic bounded `AntreanBooking<T>` dan `Comparator` berlapis
- `eksepsi` — Hierarki custom exception `SisakoException`
- `basisdata` — Koneksi `Singleton` dan pola `DAO` + `Factory`
- `layanan` — Validasi masukan, layanan transaksi sewa, dan thread latar belakang
- `berkas` — Ekspor laporan `.csv`, laporan `.txt`, dan cetak kwitansi
- `gui` — Komponen tampilan Swing dan `KontrolKost` (Controller MVC)
