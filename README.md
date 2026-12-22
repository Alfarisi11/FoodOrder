# FoodOrder

FoodOrder adalah aplikasi pemesanan makanan berbasis web yang dibangun menggunakan Spring Boot, Thymeleaf, dan MySQL. Aplikasi menyediakan dua peran utama:

- **Pembeli**: mengisi identitas, melihat menu, mengelola keranjang, membuat pesanan, melakukan pembayaran, dan melihat riwayat pesanan.
- **Penjual**: mengelola menu, memantau kas, dan melihat pesanan masuk secara otomatis.

## Teknologi

- Java 25
- Spring Boot 4.2.0
- Spring MVC
- Thymeleaf
- Spring JDBC
- Maven
- MySQL
- Docker

## Fitur

### Pembeli

- Login dengan akun demo pembeli
- Penyimpanan identitas dan saldo pembeli
- Melihat daftar makanan dan minuman beserta stok
- Menambah atau menghapus item keranjang
- Membuat pesanan dan membayar tagihan
- Mendukung pembayaran Tunai dan QRIS
- Melihat riwayat pesanan
- Melakukan validasi stok dan saldo

### Penjual

- Login dengan akun demo penjual
- Menambah, mengubah, dan menghapus menu
- Memantau pesanan masuk tanpa memuat ulang halaman
- Melihat saldo awal, keuntungan, dan total kas
- Menerima notifikasi pesanan baru dan pesanan lunas

## Persyaratan

- Java 25
- Maven Wrapper yang tersedia dalam proyek
- MySQL 8 atau kompatibel
- Docker dan Docker Compose, bila dijalankan melalui container

## Struktur Database

Database menggunakan tabel berikut:

- `categories`
- `restaurants`
- `users`
- `menu_items`
- `cart_items`
- `orders`
- `order_items`
- `payments`

Inisialisasi tabel dan data awal tersedia di [schema.sql](schema.sql).

## Konfigurasi Database

Nilai default aplikasi ada di [application.properties](src/main/resources/application.properties):

| Pengaturan | Variabel | Default |
| --- | --- | --- |
| Port aplikasi | `PORT` | `8080` |
| Host database | `DB_HOST` | `localhost` |
| Port database | `DB_PORT` | `3305` |
| Nama database | `DB_NAME` | `foodorder` |
| Pengguna database | `DB_USER` | `fo_app` |
| Password database | `DB_PASSWORD` | `fo12345` |
| Password akun demo | `DEMO_PASSWORD` | `123` |

## Menjalankan dengan MySQL Lokal

### 1. Buat database dan akun MySQL

Sesuaikan nama database, akun, dan password dengan variabel aplikasi. Contoh konfigurasi dengan akun default:

```sql
CREATE DATABASE foodorder;
CREATE USER 'fo_app'@'%' IDENTIFIED BY 'fo12345';
GRANT ALL PRIVILEGES ON foodorder.* TO 'fo_app'@'%';
FLUSH PRIVILEGES;
```

Lalu jalankan `schema.sql` pada database `foodorder`.

Jika MySQL berjalan pada port selain `3305`, atur variabel `DB_PORT`.

### 2. Jalankan aplikasi

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Command Prompt atau terminal lain:

```powershell
.\mvnw spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Buka `http://localhost:8080/login`.

## Akun Demo

Saat aplikasi pertama kali dijalankan, sistem membuat akun pembeli dan penjual:

| Peran | Email | Password |
| --- | --- | --- |
| Pembeli | `pembeli@mail.com` | `123` |
| Penjual | `penjual@mail.com` | `123` |

Password demo dapat diganti melalui variabel lingkungan `DEMO_PASSWORD` sebelum aplikasi dijalankan.

## Menjalankan dengan Docker

Build image:

```bash
docker build -t foodorder .
```

Jalankan container:

```bash
docker run --name foodorder-app -p 8080:8080 `
  -e DB_HOST=<host_mysql> `
  -e DB_PORT=3306 `
  -e DB_NAME=foodorder `
  -e DB_USER=<user_mysql> `
  -e DB_PASSWORD=<password_mysql> `
  -e DEMO_PASSWORD=123 `
  foodorder
```

Di PowerShell, gunakan karakter backtick `` ` `` seperti contoh di atas untuk melanjutkan baris. Di Linux/macOS, gunakan backslash `\`.

Database MySQL harus sudah dibuat dan `schema.sql` harus sudah dijalankan sebelum aplikasi dimulai.

## Build JAR

```bash
.\mvnw.cmd clean package
```

File JAR akan tersedia di:

```text
target/foodorder-0.0.1-SNAPSHOT.jar
```

Menjalankan file JAR:

```bash
java -jar target/foodorder-0.0.1-SNAPSHOT.jar
```

## Menjalankan Tes

```bash
.\mvnw.cmd test
```

## Alur Penggunaan

1. Buka halaman login.
2. Masuk sebagai pembeli atau penjual.
3. Pembeli mengisi nama pada halaman identitas.
4. Pembeli memilih menu, menambah item ke keranjang, lalu membuat pesanan.
5. Pembeli memilih metode Tunai atau QRIS pada bagian pembayaran.
6. Penjual dapat memantau pesanan baru dan status pembayaran pada panel penjual.

## Environment Variables

Contoh menjalankan aplikasi dengan konfigurasi khusus:

```powershell
$env:PORT="8080"
$env:DB_HOST="127.0.0.1"
$env:DB_PORT="3305"
$env:DB_NAME="foodorder"
$env:DB_USER="fo_app"
$env:DB_PASSWORD="fo12345"
$env:DEMO_PASSWORD="123"
.\mvnw.cmd spring-boot:run
```
