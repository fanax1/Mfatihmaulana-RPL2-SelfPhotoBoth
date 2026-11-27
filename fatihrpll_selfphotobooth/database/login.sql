-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3307
-- Generation Time: Nov 27, 2026 at 03:16 AM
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
-- Database: `login`
--

-- --------------------------------------------------------

--
-- Table structure for table `template_foto`
--

CREATE TABLE `template_foto` (
  `id` int(11) NOT NULL,
  `kode_template` varchar(20) NOT NULL,
  `nama_template` varchar(100) NOT NULL,
  `harga_per_cetak` int(11) NOT NULL,
  `stok_kertas` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `template_foto`
--

INSERT INTO `template_foto` (`id`, `kode_template`, `nama_template`, `harga_per_cetak`, `stok_kertas`) VALUES
(1, 'TPL-01', 'Classic Strip 4R (3 Pose)', 25000, 100),
(2, 'TPL-02', 'Retro Polaroid Grid', 30000, 80),
(3, 'TPL-03', 'Minimalist Monokrom Frame', 35000, 60);

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_sesi`
--

CREATE TABLE `transaksi_sesi` (
  `id` int(11) NOT NULL,
  `kode_sesi` varchar(30) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `nama_template` varchar(100) NOT NULL,
  `jumlah_cetakan` int(11) NOT NULL,
  `total_biaya` int(11) NOT NULL,
  `status_pembayaran` varchar(30) NOT NULL,
  `waktu_sesi` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi_sesi`
--

INSERT INTO `transaksi_sesi` (`id`, `kode_sesi`, `email`, `nama_template`, `jumlah_cetakan`, `total_biaya`, `status_pembayaran`, `waktu_sesi`) VALUES
(1, 'SESI-99495', NULL, 'Minimalist Monokrom Frame', 4, 140000, 'Sudah Dibayar', '2026-11-20 09:22:49'),
(2, 'SESI-11481', 'fthhmaulana@gmail.com', 'Retro Polaroid Grid', 2, 60000, 'Sudah Dibayar', '2026-11-26 16:48:58'),
(3, 'SESI-40303', 'rendipraroro@gmail.com', 'Retro Polaroid Grid', 10, 300000, 'Sudah Dibayar', '2026-11-26 16:49:22'),
(4, 'SESI-64118', 'ahmadyajidlimi@gmail.com', 'Minimalist Monokrom Frame', 6, 210000, 'Sudah Dibayar', '2026-11-26 16:49:58');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`) VALUES
(1, 'admin', 'admin123');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `template_foto`
--
ALTER TABLE `template_foto`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `transaksi_sesi`
--
ALTER TABLE `transaksi_sesi`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `template_foto`
--
ALTER TABLE `template_foto`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `transaksi_sesi`
--
ALTER TABLE `transaksi_sesi`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
