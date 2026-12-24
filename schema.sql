-- Jalankan sekali di database kosong (tanpa CREATE DATABASE / USE: pakai database dari hosting)

CREATE TABLE categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(50) NOT NULL);

CREATE TABLE restaurants (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  alamat VARCHAR(255),
  saldo_awal DECIMAL(14,0) NOT NULL DEFAULT 500000,
  keuntungan DECIMAL(14,0) NOT NULL DEFAULT 0);

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NULL UNIQUE,
  password_hash VARCHAR(255) NULL,
  peran ENUM('PEMBELI','PENJUAL') NOT NULL,
  alamat VARCHAR(255),
  telepon VARCHAR(20),
  pembeli_id VARCHAR(20) NULL UNIQUE,
  masuk_lewat VARCHAR(100) NULL,
  saldo DECIMAL(12,0) NOT NULL DEFAULT 0);

CREATE TABLE menu_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  restaurant_id INT NOT NULL DEFAULT 1,
  category_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  harga DECIMAL(10,0) NOT NULL,
  stok INT NOT NULL,
  jenis ENUM('FOOD','DRINK') NOT NULL,
  detail VARCHAR(100),
  aktif BOOLEAN DEFAULT TRUE,
  gambar MEDIUMBLOB NULL,
  gambar_tipe VARCHAR(50) NULL,
  FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
  FOREIGN KEY (category_id) REFERENCES categories(id));

CREATE TABLE cart_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  menu_item_id INT NOT NULL,
  jumlah INT NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE CASCADE);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  total DECIMAL(12,0) NOT NULL,
  status VARCHAR(30) NOT NULL,
  dibuat_pada TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id));

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  menu_item_id INT NULL,
  jumlah INT NOT NULL,
  harga_saat_pesan DECIMAL(10,0) NOT NULL,
  nama_saat_pesan VARCHAR(100) NOT NULL DEFAULT '',
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (menu_item_id) REFERENCES menu_items(id) ON DELETE SET NULL);

CREATE TABLE payments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL UNIQUE,
  metode VARCHAR(20) NOT NULL,
  jumlah_bayar DECIMAL(12,0) NOT NULL,
  kembalian DECIMAL(12,0) DEFAULT 0,
  status VARCHAR(20) NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id));

INSERT INTO categories (nama) VALUES ('Makanan'), ('Minuman');
INSERT INTO restaurants (nama, alamat) VALUES ('Warung FoodOrder', 'Gresik');
INSERT INTO menu_items (category_id, nama, harga, stok, jenis, detail) VALUES
  (1, 'Nasi Goreng', 15000, 20, 'FOOD', 'Makanan berat'),
  (1, 'Mie Ayam', 12000, 15, 'FOOD', 'Berkuah'),
  (2, 'Es Teh', 4000, 30, 'DRINK', 'Sedang');
