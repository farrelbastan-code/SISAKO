-- Dibantu AI untuk membuat skema tabel MySQL 3 entitas berelasi dan data awal SISAKO
CREATE DATABASE IF NOT EXISTS sisako
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE sisako;

-- 1. Entitas Utama Pertama: Kamar
CREATE TABLE IF NOT EXISTS kamar (
  kode_kamar VARCHAR(10) NOT NULL PRIMARY KEY,
  nomor_kamar VARCHAR(15) NOT NULL,
  lantai INT NOT NULL,
  tipe_kamar VARCHAR(20) NOT NULL,
  tarif_bulanan DOUBLE NOT NULL,
  status_kamar VARCHAR(20) NOT NULL DEFAULT 'TERSEDIA',
  kapasitas_orang INT NULL,
  daya_pk DOUBLE NULL,
  sisa_kwh DOUBLE NULL,
  kamar_mandi_dalam BOOLEAN NULL,
  jadwal_bersih_terakhir DATE NULL
);

-- 2. Entitas Utama Kedua: Penghuni
CREATE TABLE IF NOT EXISTS penghuni (
  nik VARCHAR(20) NOT NULL PRIMARY KEY,
  nama_lengkap VARCHAR(80) NOT NULL,
  no_telepon VARCHAR(20) NOT NULL,
  pekerjaan VARCHAR(40) NOT NULL
);

-- 3. Entitas Utama Ketiga (Transaksi Berelasi): Kontrak Sewa
CREATE TABLE IF NOT EXISTS kontrak_sewa (
  nomor_kontrak VARCHAR(20) NOT NULL PRIMARY KEY,
  nik_penghuni VARCHAR(20) NOT NULL,
  kode_kamar VARCHAR(10) NOT NULL,
  tanggal_mulai DATE NOT NULL,
  tanggal_jatuh_tempo DATE NOT NULL,
  tanggal_selesai DATE NULL,
  durasi_bulan INT NOT NULL,
  biaya_deposit DOUBLE NOT NULL,
  total_tagihan DOUBLE NOT NULL,
  denda_dibayar DOUBLE NOT NULL DEFAULT 0,
  CONSTRAINT fk_kontrak_penghuni FOREIGN KEY (nik_penghuni)
    REFERENCES penghuni(nik) ON UPDATE CASCADE,
  CONSTRAINT fk_kontrak_kamar FOREIGN KEY (kode_kamar)
    REFERENCES kamar(kode_kamar) ON UPDATE CASCADE
);

-- Data contoh awal (mencakup kamar tersedia, terisi, perbaikan, token kritis, dan kontrak lewat tempo)
INSERT INTO kamar VALUES
('KMR-101', 'A-01', 1, 'Reguler', 750000, 'TERSEDIA', 1, NULL, NULL, NULL, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
('KMR-102', 'A-02', 1, 'Reguler', 800000, 'TERISI', 2, NULL, NULL, NULL, DATE_SUB(CURDATE(), INTERVAL 3 DAY)),
('KMR-201', 'B-01', 2, 'AC', 1200000, 'TERSEDIA', NULL, 0.5, 45.0, NULL, DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
('KMR-202', 'B-02', 2, 'AC', 1250000, 'TERSEDIA', NULL, 1.0, 4.5, NULL, DATE_SUB(CURDATE(), INTERVAL 2 DAY)),
('KMR-301', 'V-01', 3, 'VIP', 1800000, 'TERSEDIA', NULL, NULL, 60.0, TRUE, NULL),
('KMR-302', 'V-02', 3, 'VIP', 1850000, 'PERBAIKAN', NULL, NULL, 25.0, TRUE, NULL);

INSERT INTO penghuni VALUES
('1271012106070001', 'Budi Santoso', '081234567890', 'Mahasiswa'),
('1271011508050002', 'Siti Aminah', '082198765432', 'Karyawan Swasta');

INSERT INTO kontrak_sewa VALUES
('KTR-0001', '1271012106070001', 'KMR-102', DATE_SUB(CURDATE(), INTERVAL 35 DAY),
 DATE_SUB(CURDATE(), INTERVAL 5 DAY), NULL, 1, 200000, 1000000, 0);