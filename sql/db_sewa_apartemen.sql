-- Skema database (opsional: aplikasi membuatnya otomatis saat klik "Koneksi MySQL")
CREATE DATABASE IF NOT EXISTS db_sewa_apartemen CHARACTER SET utf8 COLLATE utf8_general_ci;
USE db_sewa_apartemen;

CREATE TABLE IF NOT EXISTS penyewa (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  tipe_unit VARCHAR(30) NOT NULL,
  pekerjaan VARCHAR(30) NOT NULL,
  metode_bayar VARCHAR(30) NOT NULL,
  lama_tinggal INT NOT NULL,
  rasio_sewa INT NOT NULL,
  riwayat_terlambat INT NOT NULL,
  status_pembayaran VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
