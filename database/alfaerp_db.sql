-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jul 16, 2026 at 06:08 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `alfaerp_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `tb_barang`
--

CREATE TABLE `tb_barang` (
  `id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `nama_barang` varchar(150) NOT NULL,
  `kategori` varchar(50) DEFAULT NULL,
  `id_supplier` int(11) DEFAULT NULL,
  `harga_beli` decimal(12,2) NOT NULL DEFAULT 0.00,
  `harga_jual` decimal(12,2) NOT NULL DEFAULT 0.00,
  `stok_minimum` int(11) NOT NULL DEFAULT 10,
  `status` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_barang`
--

INSERT INTO `tb_barang` (`id`, `kode_barang`, `nama_barang`, `kategori`, `id_supplier`, `harga_beli`, `harga_jual`, `stok_minimum`, `status`) VALUES
(1, 'BRG-001', 'Indomie Goreng', 'Makanan', 1, 2500.00, 3000.00, 50, 'aktif'),
(2, 'BRG-002', 'Aqua Botol 600ml', 'Minuman', 6, 2800.00, 3500.00, 40, 'aktif'),
(3, 'BRG-003', 'Rinso Anti Noda 800g', 'Kebersihan', 2, 12000.00, 15000.00, 20, 'aktif'),
(4, 'BRG-004', 'Beng-Beng', 'Snack', 3, 1200.00, 1500.00, 60, 'aktif'),
(5, 'BRG-005', 'Beras Premium 5kg', 'Sembako', 4, 58000.00, 65000.00, 15, 'aktif'),
(6, 'BRG-006', 'Minyak Goreng 2L', 'Sembako', 4, 28000.00, 32000.00, 15, 'aktif'),
(7, 'BRG-007', 'Nescafe Classic 100g', 'Minuman', 7, 32000.00, 38000.00, 20, 'aktif'),
(8, 'BRG-008', 'Coca-Cola 390ml', 'Minuman', 8, 4500.00, 6000.00, 40, 'aktif'),
(9, 'BRG-009', 'Aqua Galon 19L', 'Minuman', 9, 16000.00, 20000.00, 25, 'aktif'),
(10, 'BRG-010', 'Ultra Milk Coklat 250ml', 'Minuman', 10, 4800.00, 6000.00, 30, 'aktif'),
(11, 'BRG-011', 'Gery Chocolatos', 'Snack', 11, 1200.00, 1800.00, 50, 'aktif'),
(12, 'BRG-012', 'So Klin Pewangi 900ml', 'Kebersihan', 12, 12500.00, 16000.00, 15, 'aktif'),
(13, 'BRG-013', 'Mie Sedaap Goreng', 'Makanan', 13, 2700.00, 3200.00, 60, 'aktif'),
(14, 'BRG-014', 'Tolak Angin Cair 15ml', 'Minuman', 14, 4000.00, 5000.00, 30, 'aktif'),
(15, 'BRG-015', 'Extra Joss 6g', 'Minuman', 15, 1200.00, 1800.00, 40, 'aktif'),
(16, 'BRG-016', 'Sasa Bumbu Masak 500g', 'Sembako', 16, 9000.00, 11000.00, 20, 'aktif'),
(17, 'BRG-017', 'Gulaku Gula Pasir 1kg', 'Sembako', 17, 15000.00, 17500.00, 25, 'aktif'),
(18, 'BRG-018', 'Sari Roti Tawar', 'Makanan', 18, 13000.00, 15500.00, 20, 'aktif'),
(19, 'BRG-019', 'Ceres Meises Coklat 250g', 'Sembako', 19, 15500.00, 18500.00, 15, 'aktif'),
(20, 'BRG-020', 'Oreo Original 137g', 'Snack', 20, 8500.00, 10500.00, 30, 'aktif'),
(21, 'BRG-021', 'Kopiko 78C 24 pcs', 'Snack', 21, 9500.00, 12000.00, 25, 'aktif'),
(22, 'BRG-022', 'Larutan Cap Kaki Tiga 500ml', 'Minuman', 22, 6500.00, 8000.00, 20, 'aktif'),
(23, 'BRG-023', 'Yakult 5s', 'Minuman', 23, 8500.00, 10000.00, 30, 'aktif'),
(24, 'BRG-024', 'Diamond Susu UHT 1L', 'Minuman', 24, 16500.00, 20000.00, 20, 'aktif'),
(25, 'BRG-025', 'Frisian Flag Kental Manis 370g', 'Makanan', 25, 13500.00, 16500.00, 25, 'aktif'),
(26, 'BRG-026', 'Campina Es Krim Cup 65ml', 'Makanan', 26, 3500.00, 5000.00, 40, 'aktif'),
(27, 'BRG-027', 'Arnott\'s Better Choco', 'Snack', 27, 11000.00, 14000.00, 20, 'aktif'),
(28, 'BRG-028', 'Monde Butter Cookies 400g', 'Snack', 28, 22000.00, 27000.00, 15, 'aktif'),
(29, 'BRG-029', 'Torabika Cappuccino Sachet', 'Minuman', 29, 1300.00, 1800.00, 50, 'aktif'),
(30, 'BRG-030', 'So Good Nugget Ayam 500g', 'Makanan', 30, 27000.00, 32000.00, 15, 'aktif'),
(31, 'BRG-031', 'Fiesta Nugget 500g', 'Makanan', 31, 26000.00, 31000.00, 15, 'aktif'),
(32, 'BRG-032', 'So Nice Sosis Ayam', 'Makanan', 32, 18000.00, 22000.00, 20, 'aktif'),
(33, 'BRG-033', 'Hydro Coco 250ml', 'Minuman', 33, 6000.00, 7500.00, 30, 'aktif'),
(34, 'BRG-034', 'Ellips Vitamin Rambut 6s', 'Perawatan & Kebersihan', 34, 8000.00, 10000.00, 25, 'aktif'),
(35, 'BRG-035', 'Marimas Minuman Serbuk', 'Minuman', 35, 800.00, 1200.00, 60, 'aktif'),
(36, 'BRG-036', 'Ajinomoto MSG 250g', 'Sembako', 36, 6500.00, 8000.00, 30, 'aktif'),
(37, 'BRG-037', 'Kecap ABC 275ml', 'Sembako', 37, 9000.00, 11500.00, 25, 'aktif'),
(38, 'BRG-038', 'Kerupuk Finna 250g', 'Sembako', 38, 7500.00, 9500.00, 20, 'aktif'),
(39, 'BRG-039', 'Siantar Top French Fries 2000', 'Snack', 39, 3500.00, 4500.00, 40, 'aktif'),
(40, 'BRG-040', 'Taro Net Snack', 'Snack', 40, 1500.00, 2000.00, 50, 'aktif'),
(41, 'BRG-041', 'Softex Pembalut Reguler', 'Perawatan & Kebersihan', 41, 8500.00, 11000.00, 20, 'aktif'),
(42, 'BRG-042', 'Attack Detergen 800g', 'Kebersihan', 42, 15500.00, 19000.00, 20, 'aktif'),
(43, 'BRG-043', 'Mama Lemon 800ml', 'Kebersihan', 43, 9500.00, 12000.00, 25, 'aktif'),
(44, 'BRG-044', 'Vanish 425ml', 'Perawatan & Kebersihan', 44, 22000.00, 27000.00, 15, 'aktif'),
(45, 'BRG-045', 'Pantene Shampoo 480ml', 'Perawatan & Kebersihan', 45, 27000.00, 33000.00, 15, 'aktif'),
(46, 'BRG-046', 'Garnier Micellar Water 400ml', 'Perawatan & Kebersihan', 46, 45000.00, 55000.00, 10, 'aktif');

-- --------------------------------------------------------

--
-- Table structure for table `tb_detail_pembelian`
--

CREATE TABLE `tb_detail_pembelian` (
  `id` int(11) NOT NULL,
  `id_pembelian` int(11) NOT NULL,
  `id_barang` int(11) NOT NULL,
  `jumlah_pesan` decimal(12,2) NOT NULL DEFAULT 0.00,
  `jumlah_terima` decimal(12,2) NOT NULL DEFAULT 0.00,
  `harga_beli` decimal(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_detail_pembelian`
--

INSERT INTO `tb_detail_pembelian` (`id`, `id_pembelian`, `id_barang`, `jumlah_pesan`, `jumlah_terima`, `harga_beli`) VALUES
(1, 1, 1, 100.00, 100.00, 2500.00),
(2, 1, 4, 150.00, 150.00, 1200.00),
(3, 2, 5, 30.00, 30.00, 58000.00),
(4, 2, 6, 25.00, 25.00, 28000.00),
(5, 3, 3, 70.00, 70.00, 12000.00),
(6, 3, 2, 40.00, 40.00, 2800.00),
(7, 4, 2, 1.00, 1.00, 2800.00),
(8, 5, 5, 5.00, 0.00, 58000.00),
(9, 6, 1, 20.00, 0.00, 2500.00),
(10, 7, 8, 20.00, 20.00, 2200.00),
(11, 8, 3, 20.00, 0.00, 12000.00),
(12, 9, 5, 10.00, 0.00, 58000.00),
(13, 9, 6, 20.00, 0.00, 28000.00);

-- --------------------------------------------------------

--
-- Table structure for table `tb_detail_penjualan`
--

CREATE TABLE `tb_detail_penjualan` (
  `id` int(11) NOT NULL,
  `id_penjualan` int(11) NOT NULL,
  `id_barang` int(11) NOT NULL,
  `jumlah` decimal(12,2) NOT NULL DEFAULT 0.00,
  `harga_jual` decimal(12,2) NOT NULL DEFAULT 0.00,
  `subtotal` decimal(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_detail_penjualan`
--

INSERT INTO `tb_detail_penjualan` (`id`, `id_penjualan`, `id_barang`, `jumlah`, `harga_jual`, `subtotal`) VALUES
(1, 1, 1, 1.00, 3000.00, 3000.00),
(2, 1, 2, 1.00, 3500.00, 3500.00),
(3, 1, 4, 2.00, 1500.00, 3000.00),
(4, 2, 3, 1.00, 15000.00, 15000.00),
(5, 2, 8, 1.00, 2800.00, 2800.00),
(6, 3, 4, 1.00, 1500.00, 1500.00),
(7, 3, 1, 5.00, 3000.00, 15000.00),
(8, 4, 1, 3.00, 3000.00, 9000.00),
(9, 5, 8, 2.00, 2800.00, 5600.00),
(10, 5, 2, 1.00, 3500.00, 3500.00),
(11, 6, 6, 1.00, 32000.00, 32000.00),
(12, 6, 5, 1.00, 65000.00, 65000.00),
(13, 7, 3, 1.00, 15000.00, 15000.00),
(14, 8, 4, 5.00, 1500.00, 7500.00),
(15, 8, 3, 2.00, 15000.00, 30000.00),
(16, 9, 7, 2.00, 4000.00, 8000.00),
(17, 10, 3, 2.00, 15000.00, 30000.00),
(18, 10, 6, 1.00, 32000.00, 32000.00),
(19, 10, 1, 5.00, 3000.00, 15000.00),
(20, 10, 5, 1.00, 65000.00, 65000.00),
(21, 11, 3, 2.00, 15000.00, 30000.00),
(22, 11, 1, 5.00, 3000.00, 15000.00),
(23, 12, 7, 2.00, 4000.00, 8000.00),
(24, 13, 3, 5.00, 15000.00, 75000.00);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pembelian`
--

CREATE TABLE `tb_pembelian` (
  `id` int(11) NOT NULL,
  `no_pesanan` varchar(30) NOT NULL,
  `id_supplier` int(11) NOT NULL,
  `id_pengguna` int(11) NOT NULL,
  `status` enum('diajukan','dikirim','diterima') NOT NULL DEFAULT 'diajukan',
  `tgl_pesan` datetime DEFAULT current_timestamp(),
  `tgl_terima` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_pembelian`
--

INSERT INTO `tb_pembelian` (`id`, `no_pesanan`, `id_supplier`, `id_pengguna`, `status`, `tgl_pesan`, `tgl_terima`) VALUES
(1, 'PO-0001', 1, 5, 'diterima', '2026-06-20 09:00:00', '2026-06-22 14:00:00'),
(2, 'PO-0002', 4, 5, 'diterima', '2026-06-25 10:30:00', '2026-07-02 13:24:36'),
(3, 'PO-0003', 2, 1, 'diterima', '2026-07-02 14:17:59', '2026-07-02 14:18:44'),
(4, 'PO-0004', 6, 1, 'diterima', '2026-07-02 14:52:58', '2026-07-02 14:53:24'),
(5, 'PO-0005', 4, 1, 'dikirim', '2026-07-06 14:16:58', NULL),
(6, 'PO-0006', 1, 1, 'dikirim', '2026-07-07 16:39:07', NULL),
(7, 'PO-0007', 2, 1, 'diterima', '2026-07-07 16:40:48', '2026-07-07 16:41:34'),
(8, 'PO-0008', 2, 1, 'dikirim', '2026-07-08 22:45:29', NULL),
(9, 'PO-0009', 4, 1, 'diajukan', '2026-07-09 16:57:39', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pengaturan`
--

CREATE TABLE `tb_pengaturan` (
  `id` int(11) NOT NULL DEFAULT 1,
  `nama_toko` varchar(150) NOT NULL,
  `alamat` varchar(255) DEFAULT NULL,
  `telepon` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `kota_provinsi` varchar(150) DEFAULT NULL,
  `notif_stok_kritis` tinyint(1) NOT NULL DEFAULT 1,
  `stok_minimum_default` int(11) NOT NULL DEFAULT 10,
  `ppn_persen` decimal(5,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_pengaturan`
--

INSERT INTO `tb_pengaturan` (`id`, `nama_toko`, `alamat`, `telepon`, `email`, `kota_provinsi`, `notif_stok_kritis`, `stok_minimum_default`, `ppn_persen`) VALUES
(1, 'Alfateka Cabang Palopo', 'Jl. Andi Djemma No. 1, Palopo', '0471-123456', 'Palopo@alfateka.co.id', 'Palopo, Sulawesi Selatan', 1, 10, 11.00);

-- --------------------------------------------------------

--
-- Table structure for table `tb_pengguna`
--

CREATE TABLE `tb_pengguna` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(32) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `peran` enum('admin','kepala_toko','kasir','gudang','pembelian') NOT NULL,
  `status` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif',
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_pengguna`
--

INSERT INTO `tb_pengguna` (`id`, `username`, `password`, `nama_lengkap`, `peran`, `status`, `created_at`) VALUES
(1, 'admin', 'c4ca4238a0b923820dcc509a6f75849b', 'Budi Hartono', 'admin', 'aktif', '2026-07-01 12:51:25'),
(2, 'kepala', 'c81e728d9d4c2f636f067f89cc14862c', 'Siti Rahayu', 'kepala_toko', 'aktif', '2026-07-01 12:51:25'),
(3, 'kasir1', 'eccbc87e4b5ce2fe28308fd9f2a7baf3', 'Andi Saputra', 'kasir', 'aktif', '2026-07-01 12:51:25'),
(4, 'gudang1', 'a87ff679a2f3e71d9181a67b7542122c', 'Joko Prasetyo', 'gudang', 'aktif', '2026-07-01 12:51:25'),
(5, 'pembelian1', 'e4da3b7fbbce2345d7772b0674a318d5', 'Rina Marlina', 'pembelian', 'aktif', '2026-07-01 12:51:25'),
(6, 'kasir2', '182be0c5cdcd5072bb1864cdee4d3d6e', 'Fahrul Siregar', 'kasir', 'nonaktif', '2026-07-09 14:10:59');

-- --------------------------------------------------------

--
-- Table structure for table `tb_penjualan`
--

CREATE TABLE `tb_penjualan` (
  `id` int(11) NOT NULL,
  `no_transaksi` varchar(30) NOT NULL,
  `id_kasir` int(11) NOT NULL,
  `total_harga` decimal(12,2) NOT NULL DEFAULT 0.00,
  `metode_bayar` enum('tunai','transfer') NOT NULL DEFAULT 'tunai',
  `nominal_bayar` decimal(12,2) NOT NULL DEFAULT 0.00,
  `kembalian` decimal(12,2) NOT NULL DEFAULT 0.00,
  `tgl_jual` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_penjualan`
--

INSERT INTO `tb_penjualan` (`id`, `no_transaksi`, `id_kasir`, `total_harga`, `metode_bayar`, `nominal_bayar`, `kembalian`, `tgl_jual`) VALUES
(1, 'TR-00001', 3, 9500.00, 'tunai', 10000.00, 500.00, '2026-06-29 10:15:00'),
(2, 'TR-00002', 3, 17000.00, 'tunai', 20000.00, 3000.00, '2026-06-29 11:40:00'),
(3, 'TR-00003', 1, 16500.00, 'tunai', 20000.00, 3500.00, '2026-07-02 14:54:30'),
(4, 'TR-00004', 3, 9000.00, 'tunai', 10000.00, 1000.00, '2026-07-05 22:43:18'),
(5, 'TR-00005', 3, 10101.00, 'tunai', 15000.00, 4899.00, '2026-07-05 22:58:33'),
(6, 'TR-00006', 3, 107670.00, 'tunai', 110000.00, 2330.00, '2026-07-05 23:24:05'),
(7, 'TR-00007', 3, 16650.00, 'tunai', 20000.00, 3350.00, '2026-07-05 23:25:21'),
(8, 'TR-00008', 1, 41625.00, 'tunai', 50000.00, 8375.00, '2026-07-07 16:44:33'),
(9, 'TR-00009', 1, 8880.00, 'tunai', 10000.00, 1120.00, '2026-07-08 20:34:53'),
(10, 'TR-00010', 1, 157620.00, 'transfer', 157620.00, 0.00, '2026-07-08 20:41:36'),
(11, 'TR-00011', 1, 49950.00, 'tunai', 50000.00, 50.00, '2026-07-09 17:09:45'),
(12, 'TR-00012', 1, 8880.00, 'tunai', 10000.00, 1120.00, '2026-07-10 15:35:02'),
(13, 'TR-00013', 1, 83250.00, 'transfer', 85000.00, 1750.00, '2026-07-15 17:18:57');

-- --------------------------------------------------------

--
-- Table structure for table `tb_stok`
--

CREATE TABLE `tb_stok` (
  `id` int(11) NOT NULL,
  `id_barang` int(11) NOT NULL,
  `jumlah_stok` decimal(12,2) NOT NULL DEFAULT 0.00,
  `tgl_update` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_stok`
--

INSERT INTO `tb_stok` (`id`, `id_barang`, `jumlah_stok`, `tgl_update`) VALUES
(1, 1, 2.00, '2026-07-09 17:09:45'),
(2, 2, 25.00, '2026-07-05 22:58:33'),
(3, 3, 66.00, '2026-07-15 17:18:57'),
(4, 4, 94.00, '2026-07-07 16:44:33'),
(5, 5, 34.00, '2026-07-08 20:41:36'),
(6, 6, 63.00, '2026-07-08 20:41:36'),
(7, 7, 91.00, '2026-07-10 15:35:02'),
(8, 8, 30.00, '2026-07-07 16:41:34'),
(10, 10, 0.00, '2026-07-09 13:53:42'),
(12, 12, 0.00, '2026-07-10 19:15:52');

-- --------------------------------------------------------

--
-- Table structure for table `tb_supplier`
--

CREATE TABLE `tb_supplier` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `telepon` varchar(20) DEFAULT NULL,
  `alamat` varchar(200) DEFAULT NULL,
  `jenis_barang` varchar(100) DEFAULT NULL,
  `status` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `tb_supplier`
--

INSERT INTO `tb_supplier` (`id`, `nama`, `telepon`, `alamat`, `jenis_barang`, `status`) VALUES
(1, 'PT Indofood Sukses Makmur', '021-5795-9999', 'Jl. Sudirman Kav. 76, Jakarta', 'Makanan & Minuman', 'aktif'),
(2, 'PT Unilever Indonesia', '021-526-3000', 'Jl. Gatot Subroto Kav. 15, Jakarta', 'Perawatan & Kebersihan', 'aktif'),
(3, 'PT Mayoras Indah', '021-565-5550', 'Jl. Tomang Raya No. 21-23, Jakarta', 'Makanan Ringan', 'aktif'),
(4, 'CV Sumber Rejeki Jaya', '0411-322100', 'Jl. Veteran No. 10, Palopo', 'Sembako', 'aktif'),
(5, 'PT Sinar Sosro', '021-8840855', 'Jl. Raya Sultan Agung KM 28, Bekasi', 'Minuman Ringan', 'nonaktif'),
(6, 'PT Aqua Golden Mississippi', '0800-15-88888', 'Jl. H.r. Rasuna Said Blok X-5 Kav. 13, Jakarta', 'Minuman', 'aktif'),
(7, 'PT Nestlé Indonesia', '021-5795-9999', 'Jl. TB Simatupang Kav. 88, Jakarta Selatan', 'Makanan,Minuman', 'aktif'),
(8, 'PT Coca-Cola Europacific Partners Indonesia', '021-8990-2000', 'Jl. Jababeka Raya Blok F, Cikarang, Bekasi', 'Minuman', 'aktif'),
(9, 'PT Tirta Investama (Danone-AQUA)', '021-4602-4000', 'Jl. Pulo Lentut No. 3, Kawasan Industri Pulogadung, Jakarta Timur', 'Minuman', 'aktif'),
(10, 'PT Ultrajaya Milk Industry & Trading Tbk', '022-6803-127', 'Jl. Raya Cimareme No. 131, Padalarang, Bandung Barat', 'Minuman,Makanan', 'aktif'),
(11, 'PT Garudafood Putra Putri Jaya Tbk', '021-5793-5555', 'Jl. Bendungan Jatiluhur Raya No. 56, Jakarta Pusat', 'Makanan,Snack', 'aktif'),
(12, 'PT Wings Surya', '031-749-2000', 'Jl. Kalianak No. 22-28, Surabaya', 'Kebersihan,Perawatan & Kebersihan', 'aktif'),
(13, 'PT Sayap Mas Utama (Wings Food)', '021-6190-7000', 'Jl. Kapuk Kamal No. 88, Jakarta Utara', 'Makanan,Snack,Minuman', 'aktif'),
(14, 'PT Sido Muncul Tbk', '024-6924-2000', 'Jl. Soekarno-Hatta Km. 28, Bergas, Semarang', 'Minuman', 'aktif'),
(15, 'PT Kalbe Consumer Health', '021-4287-3888', 'Jl. Letjen Suprapto Kav. 4, Jakarta Pusat', 'Minuman', 'aktif'),
(16, 'PT Sasa Inti', '031-897-4300', 'Jl. Jenggolo No. 1, Sidoarjo', 'Sembako', 'aktif'),
(17, 'PT Budi Starch & Sweetener Tbk', '021-5292-8000', 'Jl. HR Rasuna Said Kav. 2, Jakarta Selatan', 'Sembako', 'aktif'),
(18, 'PT Nippon Indosari Corpindo Tbk', '021-8990-1213', 'Jl. Jababeka XVII Blok U, Cikarang, Bekasi', 'Makanan', 'aktif'),
(19, 'PT Perusahaan Industri Ceres', '022-665-2000', 'Jl. Industri Selatan, Cimahi, Bandung', 'Makanan,Sembako', 'aktif'),
(20, 'PT Mondelez Indonesia Manufacturing', '021-897-2222', 'Jl. Jababeka Raya Blok F No. 29-33, Cikarang, Bekasi', 'Makanan,Snack', 'aktif'),
(21, 'PT Ultra Prima Abadi (Orang Tua Group)', '021-619-0108', 'Jl. Daan Mogot Km. 14, Jakarta Barat', 'Minuman,Snack', 'aktif'),
(22, 'PT Sinde Budi Sentosa', '024-760-1970', 'Jl. Soekarno-Hatta, Ungaran, Semarang', 'Minuman', 'aktif'),
(23, 'PT Yakult Indonesia Persada', '0266-731-234', 'Jl. Raya Cicurug Km. 25, Sukabumi', 'Minuman', 'aktif'),
(24, 'PT Diamond Cold Storage', '021-4390-8000', 'Jl. Yos Sudarso Kav. 89, Jakarta Utara', 'Makanan,Minuman', 'aktif'),
(25, 'PT Frisian Flag Indonesia', '0251-824-0888', 'Jl. Raya Bogor Km. 51, Ciawi, Bogor', 'Minuman,Makanan', 'aktif'),
(26, 'PT Campina Ice Cream Industry Tbk', '031-871-2000', 'Jl. Rungkut Industri I No. 1, Surabaya', 'Makanan', 'aktif'),
(27, 'PT Arnott\'s Indonesia', '021-897-0088', 'Jl. Inti I Blok C4 No. 7, Cikarang, Bekasi', 'Snack,Makanan', 'aktif'),
(28, 'PT Monde Mahkota Biskuit', '021-5546-088', 'Jl. Kapuk Kamal Raya No. 23, Jakarta Utara', 'Snack,Makanan', 'aktif'),
(29, 'PT Torabika Eka Semesta', '021-8990-6666', 'Jl. Industri Selatan Blok W, Jababeka, Cikarang, Bekasi', 'Minuman', 'aktif'),
(30, 'PT So Good Food Manufacturing', '031-891-6000', 'Jl. Raya Betro, Sedati, Sidoarjo', 'Makanan', 'aktif'),
(31, 'PT Charoen Pokphand Indonesia Tbk', '021-6471-2000', 'Jl. Ancol VIII No. 1, Jakarta Utara', 'Makanan', 'aktif'),
(32, 'PT Japfa Comfeed Indonesia Tbk', '021-6512-107', 'Jl. Yos Sudarso, Sunter, Jakarta Utara', 'Makanan', 'aktif'),
(33, 'PT Nutrifood Indonesia', '021-4682-1000', 'Jl. Rawabali II No. 3, Jakarta Timur', 'Minuman,Makanan', 'aktif'),
(34, 'PT Kino Indonesia Tbk', '021-3192-8888', 'Jl. Tanah Abang II No. 24, Jakarta Pusat', 'Perawatan & Kebersihan,Minuman', 'aktif'),
(35, 'PT Marimas Putera Kencana', '024-658-0777', 'Jl. Kaligawe Km. 3.5, Semarang', 'Minuman', 'aktif'),
(36, 'PT Ajinomoto Indonesia', '021-570-1140', 'Jl. Jend. Sudirman Kav. 61, Jakarta Selatan', 'Sembako', 'aktif'),
(37, 'PT Heinz ABC Indonesia', '021-570-2882', 'Jl. Jend. Sudirman Kav. 61-62, Jakarta Selatan', 'Sembako,Minuman', 'aktif'),
(38, 'PT Sekar Laut Tbk', '031-897-1272', 'Jl. Jenggolo II/17, Sidoarjo', 'Sembako,Makanan', 'aktif'),
(39, 'PT Siantar Top Tbk', '031-857-5148', 'Jl. Tambak Sawah No. 21-23, Sidoarjo', 'Snack,Makanan', 'aktif'),
(40, 'PT Tiga Pilar Sejahtera Food Tbk', '021-392-0919', 'Jl. Jend. Sudirman Kav. 76, Jakarta Pusat', 'Makanan,Snack', 'aktif'),
(41, 'PT Softex Indonesia', '021-6511-9000', 'Jl. Yos Sudarso Kav. 85, Jakarta Utara', 'Perawatan & Kebersihan', 'aktif'),
(42, 'PT Kao Indonesia', '021-2988-0000', 'Jl. MT Haryono Kav. 39-40, Jakarta Selatan', 'Perawatan & Kebersihan,Kebersihan', 'aktif'),
(43, 'PT Lion Wings', '021-8990-6789', 'Jl. Inspeksi Tarum Barat, Cibitung, Bekasi', 'Kebersihan,Perawatan & Kebersihan', 'aktif'),
(44, 'PT Reckitt Benckiser Indonesia', '021-2966-1688', 'Jl. TB Simatupang Kav. 1, Jakarta Selatan', 'Kebersihan,Perawatan & Kebersihan', 'aktif'),
(45, 'PT Procter & Gamble Home Products Indonesia', '021-2965-9999', 'Jl. TB Simatupang Kav. 18, Jakarta Selatan', 'Perawatan & Kebersihan', 'aktif'),
(46, 'PT L\'Oréal Indonesia', '021-5316-1000', 'Jl. BSD Boulevard Utara, BSD City, Tangerang Selatan', 'Perawatan & Kebersihan', 'aktif');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `tb_barang`
--
ALTER TABLE `tb_barang`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `kode_barang` (`kode_barang`),
  ADD KEY `idx_barang_supplier` (`id_supplier`);

--
-- Indexes for table `tb_detail_pembelian`
--
ALTER TABLE `tb_detail_pembelian`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_pembelian` (`id_pembelian`),
  ADD KEY `id_barang` (`id_barang`);

--
-- Indexes for table `tb_detail_penjualan`
--
ALTER TABLE `tb_detail_penjualan`
  ADD PRIMARY KEY (`id`),
  ADD KEY `id_penjualan` (`id_penjualan`),
  ADD KEY `id_barang` (`id_barang`);

--
-- Indexes for table `tb_pembelian`
--
ALTER TABLE `tb_pembelian`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `no_pesanan` (`no_pesanan`),
  ADD KEY `id_supplier` (`id_supplier`),
  ADD KEY `id_pengguna` (`id_pengguna`);

--
-- Indexes for table `tb_pengaturan`
--
ALTER TABLE `tb_pengaturan`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tb_pengguna`
--
ALTER TABLE `tb_pengguna`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `tb_penjualan`
--
ALTER TABLE `tb_penjualan`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `no_transaksi` (`no_transaksi`),
  ADD KEY `id_kasir` (`id_kasir`);

--
-- Indexes for table `tb_stok`
--
ALTER TABLE `tb_stok`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `id_barang` (`id_barang`);

--
-- Indexes for table `tb_supplier`
--
ALTER TABLE `tb_supplier`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `tb_barang`
--
ALTER TABLE `tb_barang`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=47;

--
-- AUTO_INCREMENT for table `tb_detail_pembelian`
--
ALTER TABLE `tb_detail_pembelian`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `tb_detail_penjualan`
--
ALTER TABLE `tb_detail_penjualan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=25;

--
-- AUTO_INCREMENT for table `tb_pembelian`
--
ALTER TABLE `tb_pembelian`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `tb_pengguna`
--
ALTER TABLE `tb_pengguna`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `tb_penjualan`
--
ALTER TABLE `tb_penjualan`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `tb_stok`
--
ALTER TABLE `tb_stok`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `tb_supplier`
--
ALTER TABLE `tb_supplier`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=51;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `tb_barang`
--
ALTER TABLE `tb_barang`
  ADD CONSTRAINT `fk_barang_supplier` FOREIGN KEY (`id_supplier`) REFERENCES `tb_supplier` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `tb_detail_pembelian`
--
ALTER TABLE `tb_detail_pembelian`
  ADD CONSTRAINT `tb_detail_pembelian_ibfk_1` FOREIGN KEY (`id_pembelian`) REFERENCES `tb_pembelian` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `tb_detail_pembelian_ibfk_2` FOREIGN KEY (`id_barang`) REFERENCES `tb_barang` (`id`);

--
-- Constraints for table `tb_detail_penjualan`
--
ALTER TABLE `tb_detail_penjualan`
  ADD CONSTRAINT `tb_detail_penjualan_ibfk_1` FOREIGN KEY (`id_penjualan`) REFERENCES `tb_penjualan` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `tb_detail_penjualan_ibfk_2` FOREIGN KEY (`id_barang`) REFERENCES `tb_barang` (`id`);

--
-- Constraints for table `tb_pembelian`
--
ALTER TABLE `tb_pembelian`
  ADD CONSTRAINT `tb_pembelian_ibfk_1` FOREIGN KEY (`id_supplier`) REFERENCES `tb_supplier` (`id`),
  ADD CONSTRAINT `tb_pembelian_ibfk_2` FOREIGN KEY (`id_pengguna`) REFERENCES `tb_pengguna` (`id`);

--
-- Constraints for table `tb_penjualan`
--
ALTER TABLE `tb_penjualan`
  ADD CONSTRAINT `tb_penjualan_ibfk_1` FOREIGN KEY (`id_kasir`) REFERENCES `tb_pengguna` (`id`);

--
-- Constraints for table `tb_stok`
--
ALTER TABLE `tb_stok`
  ADD CONSTRAINT `tb_stok_ibfk_1` FOREIGN KEY (`id_barang`) REFERENCES `tb_barang` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
