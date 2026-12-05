-- ============================================================
-- Database : db_iklan_koran
-- Sistem   : Sistem Informasi Pemasangan Iklan Koran
-- Import   : phpMyAdmin (Laragon) -> tab Import -> pilih file ini
-- ============================================================

CREATE DATABASE IF NOT EXISTS `db_iklan_koran`
  DEFAULT CHARACTER SET utf8mb4;
USE `db_iklan_koran`;

-- Hapus objek lama dengan urutan aman (view -> transaksi -> iklan -> client -> admin).
-- Hanya objek milik db_iklan_koran; database lain tidak tersentuh.
DROP VIEW  IF EXISTS `v_detail_transaksi`;
DROP TABLE IF EXISTS `transaksi`;
DROP TABLE IF EXISTS `iklan`;
DROP TABLE IF EXISTS `client`;
DROP TABLE IF EXISTS `admin`;

-- ------------------------------------------------------------
-- Tabel admin
-- ------------------------------------------------------------
CREATE TABLE `admin` (
  `id_admin`   int         NOT NULL AUTO_INCREMENT,
  `nama`       varchar(25) NOT NULL,
  `username`   varchar(20) NOT NULL,
  `password_2` varchar(20) NOT NULL,
  `hak_akses`  varchar(20) NOT NULL,
  PRIMARY KEY (`id_admin`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Tabel client
-- ------------------------------------------------------------
CREATE TABLE `client` (
  `id_client`   int         NOT NULL AUTO_INCREMENT,
  `id_admin`    int         DEFAULT NULL,
  `nama_client` varchar(25) NOT NULL,
  `perusahaan`  varchar(50) DEFAULT NULL,
  `alamat`      varchar(50) DEFAULT NULL,
  `no_telp`     varchar(15) DEFAULT NULL,
  PRIMARY KEY (`id_client`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Tabel iklan
-- grand_total_iklan dihitung otomatis oleh MySQL:
--   frekuensi x total_ukuran x harga_satuan
-- (frekuensi berisi angka saja, mis. '3' = 3 hari tayang)
-- ------------------------------------------------------------
CREATE TABLE `iklan` (
  `id_iklan`          int          NOT NULL AUTO_INCREMENT,
  `admin_id_admin`    int          NOT NULL,
  `id_client`         int          DEFAULT NULL,
  `brand`             varchar(103) DEFAULT NULL,
  `frekuensi`         varchar(10)  DEFAULT NULL,
  `format`            varchar(20)  DEFAULT NULL,
  `total_ukuran`      int          DEFAULT NULL,
  `harga_satuan`      double       DEFAULT NULL,
  `grand_total_iklan` double GENERATED ALWAYS AS (`frekuensi` * `total_ukuran` * `harga_satuan`) STORED,
  PRIMARY KEY (`id_iklan`),
  KEY `iklan_FKIndex1` (`admin_id_admin`),
  CONSTRAINT `fk_iklan_admin` FOREIGN KEY (`admin_id_admin`) REFERENCES `admin` (`id_admin`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Tabel transaksi
-- ------------------------------------------------------------
CREATE TABLE `transaksi` (
  `id_transaksi`     int         NOT NULL AUTO_INCREMENT,
  `admin_id_admin`   int         NOT NULL,
  `iklan_id_iklan`   int         NOT NULL,
  `client_id_client` int         NOT NULL,
  `tgl_trans`        date        DEFAULT NULL,
  `id_client`        int         DEFAULT NULL,
  `id_iklan`         int         DEFAULT NULL,
  `jdwl_tayang`      varchar(30) DEFAULT NULL,
  PRIMARY KEY (`id_transaksi`),
  KEY `transaksi_FKIndex1` (`client_id_client`),
  KEY `transaksi_FKIndex2` (`iklan_id_iklan`),
  KEY `transaksi_FKIndex3` (`admin_id_admin`),
  CONSTRAINT `fk_transaksi_admin`  FOREIGN KEY (`admin_id_admin`)   REFERENCES `admin`  (`id_admin`)  ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_transaksi_client` FOREIGN KEY (`client_id_client`) REFERENCES `client` (`id_client`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_transaksi_iklan`  FOREIGN KEY (`iklan_id_iklan`)   REFERENCES `iklan`  (`id_iklan`)  ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Data dummy
-- ------------------------------------------------------------
INSERT INTO `admin` (`id_admin`, `nama`, `username`, `password_2`, `hak_akses`) VALUES
(1, 'Budi Santoso', 'admin',   'admin123', 'Administrator'),
(2, 'Siti Rahma',   'siti',    'siti123',  'Administrator'),
(3, 'Rudi Hartono', 'sekretaris', 'user123', 'User');

INSERT INTO `client` (`id_client`, `id_admin`, `nama_client`, `perusahaan`, `alamat`, `no_telp`) VALUES
(1, 1, 'Andi Saputra', 'CV Maju Jaya',   'Jl. Merdeka No. 10',     '081234567890'),
(2, 1, 'Siti Rahma',   'Toko Berkah',    'Jl. Sudirman No. 5',     '082345678901'),
(3, 2, 'Budi Santoso', 'PT Sejahtera',   'Jl. Ahmad Yani No. 21',  '083456789012'),
(4, 2, 'Rina Amelia',  'Toko Amanah',    'Jl. Veteran No. 8',      '084567890123'),
(5, 1, 'Dedi Pratama', 'CV Mitra Usaha', 'Jl. Diponegoro No. 15',  '085678901234');

INSERT INTO `iklan` (`id_iklan`, `admin_id_admin`, `id_client`, `brand`, `frekuensi`, `format`, `total_ukuran`, `harga_satuan`) VALUES
(1, 1, 1, 'Promosi Produk Maju Jaya',      '3', 'Warna',       100, 5000),
(2, 1, 2, 'Pembukaan Toko Berkah',         '2', 'Hitam Putih',  60, 3000),
(3, 2, 3, 'Lowongan Pekerjaan Sejahtera',  '5', 'Hitam Putih',  40, 3000),
(4, 2, 4, 'Layanan Masyarakat Amanah',     '1', 'Hitam Putih',  80, 2500),
(5, 1, 5, 'Promosi Perusahaan Mitra Usaha','4', 'Warna',       120, 5000);

INSERT INTO `transaksi` (`id_transaksi`, `admin_id_admin`, `iklan_id_iklan`, `client_id_client`, `tgl_trans`, `id_client`, `id_iklan`, `jdwl_tayang`) VALUES
(1, 1, 1, 1, '2026-09-01', 1, 1, '02-04 September 2026'),
(2, 1, 2, 2, '2026-09-05', 2, 2, '07-08 September 2026'),
(3, 2, 3, 3, '2026-09-10', 3, 3, '12-16 September 2026'),
(4, 2, 4, 4, '2026-09-15', 4, 4, '17 September 2026'),
(5, 1, 5, 5, '2026-09-20', 5, 5, '22-25 September 2026');

-- Lanjutkan nomor AUTO_INCREMENT setelah data dummy
ALTER TABLE `admin`     AUTO_INCREMENT = 4;
ALTER TABLE `client`    AUTO_INCREMENT = 6;
ALTER TABLE `iklan`     AUTO_INCREMENT = 6;
ALTER TABLE `transaksi` AUTO_INCREMENT = 6;

-- ------------------------------------------------------------
-- View detail transaksi (transaksi + admin + client + iklan)
-- ------------------------------------------------------------
CREATE VIEW `v_detail_transaksi` AS
SELECT
  t.`id_transaksi`      AS `id_transaksi`,
  t.`admin_id_admin`    AS `id_admin`,
  a.`nama`              AS `nama_admin`,
  t.`iklan_id_iklan`    AS `id_iklan`,
  i.`brand`             AS `brand`,
  i.`frekuensi`         AS `frekuensi`,
  i.`format`            AS `format`,
  i.`total_ukuran`      AS `total_ukuran`,
  i.`harga_satuan`      AS `harga_satuan`,
  i.`grand_total_iklan` AS `grand_total_iklan`,
  t.`client_id_client`  AS `id_client`,
  c.`nama_client`       AS `nama_client`,
  c.`perusahaan`        AS `perusahaan`,
  t.`tgl_trans`         AS `tgl_trans`,
  t.`jdwl_tayang`       AS `jdwl_tayang`
FROM `transaksi` t
JOIN `admin`  a ON a.`id_admin`  = t.`admin_id_admin`
JOIN `client` c ON c.`id_client` = t.`client_id_client`
JOIN `iklan`  i ON i.`id_iklan`  = t.`iklan_id_iklan`;
