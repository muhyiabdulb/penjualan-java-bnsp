-- Database: penjualan
CREATE DATABASE IF NOT EXISTS penjualan;
USE penjualan;

-- Clear tables
DROP TABLE IF EXISTS transaksi_penjualan;
DROP TABLE IF EXISTS barang;
DROP TABLE IF EXISTS distributor;
DROP TABLE IF EXISTS konsumen;

-- Table: konsumen
CREATE TABLE konsumen (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: distributor
CREATE TABLE distributor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_perusahaan VARCHAR(100) NOT NULL,
    kontak_person VARCHAR(100),
    alamat TEXT,
    telepon VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: barang
CREATE TABLE barang (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL,
    kategori VARCHAR(50),
    harga DECIMAL(15, 2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    distributor_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (distributor_id) REFERENCES distributor(id) ON DELETE SET NULL
);

-- Table: transaksi_penjualan
CREATE TABLE transaksi_penjualan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    konsumen_id BIGINT,
    barang_id BIGINT,
    jumlah INT NOT NULL,
    total_harga DECIMAL(15, 2) NOT NULL,
    FOREIGN KEY (konsumen_id) REFERENCES konsumen(id) ON DELETE CASCADE,
    FOREIGN KEY (barang_id) REFERENCES barang(id) ON DELETE CASCADE
);

-- 10 Konsumen
INSERT INTO konsumen (nama, alamat, telepon, email) VALUES 
('Andi Pratama', 'Jl. Sudirman No. 12', '081234567890', 'andi@gmail.com'),
('Siti Nurhaliza', 'Jl. Melati No. 45', '082198765432', 'siti@yahoo.com'),
('Budi Setiawan', 'Jl. Merdeka No. 8', '085711223344', 'budi@outlook.com'),
('Dewi Lestari', 'Jl. Anggrek No. 21', '081344556677', 'dewi@gmail.com'),
('Rizky Ramadhan', 'Jl. Pahlawan No. 5', '081299887766', 'rizky@gmail.com'),
('Lani Wijaya', 'Jl. Gajah Mada No. 10', '089877665544', 'lani@gmail.com'),
('Doni Saputra', 'Jl. Thamrin No. 3', '081222333444', 'doni@yahoo.com'),
('Maya Sari', 'Jl. Diponegoro No. 15', '081355566677', 'maya@outlook.com'),
('Eko Prasetyo', 'Jl. Gatot Subroto No. 22', '085699900011', 'eko@gmail.com'),
('Rina Amelia', 'Jl. Rasuna Said No. 7', '081233344455', 'rina@gmail.com');

-- 8 Distributor
INSERT INTO distributor (nama_perusahaan, kontak_person, alamat, telepon) VALUES 
('PT. Global Tech', 'Johan', 'Jakarta Pusat', '021-888999'),
('CV. Pangan Makmur', 'Hendra', 'Surabaya', '031-777666'),
('PT. Sinar Jaya', 'Agus', 'Semarang', '024-555444'),
('UD. Berkah Abadi', 'Siska', 'Bandung', '022-333222'),
('PT. Elektronik Maju', 'Kevin', 'Tangerang', '021-555666'),
('CV. Mebel Indah', 'Rudi', 'Jepara', '0291-111222'),
('PT. Alat Tulis Nusantara', 'Ani', 'Yogyakarta', '0274-888777'),
('Distributor Kimia Farma', 'Dodi', 'Bekasi', '021-999000');

-- 10 Barang
INSERT INTO barang (nama_barang, kategori, harga, stok, distributor_id) VALUES 
('Laptop Thinkpad X1', 'Elektronik', 25000000, 10, 1),
('Monitor 4K LG', 'Elektronik', 4500000, 15, 1),
('Kopi Gayo 1kg', 'F&B', 150000, 40, 2),
('Madu Murni 500ml', 'F&B', 85000, 80, 2),
('Meja Kerja Minimalis', 'Furniture', 1200000, 5, 6),
('Kursi Gaming Secretlab', 'Furniture', 5500000, 8, 6),
('Smartphone Galaxy S23', 'Elektronik', 13000000, 12, 5),
('Keyboard Mechanical Varmilo', 'Elektronik', 1800000, 20, 5),
('Kertas A4 Sinar Dunia', 'Stationery', 55000, 200, 7),
('Pulpen Pilot Hi-Tec', 'Stationery', 15000, 500, 7);

-- 8 Transaksi
INSERT INTO transaksi_penjualan (konsumen_id, barang_id, jumlah, total_harga) VALUES 
(1, 1, 1, 25000000),
(2, 3, 2, 300000),
(3, 5, 1, 1200000),
(4, 2, 1, 4500000),
(5, 4, 3, 255000),
(6, 7, 1, 13000000),
(7, 9, 10, 550000),
(8, 10, 5, 75000);
