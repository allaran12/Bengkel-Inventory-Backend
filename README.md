# Backend Sistem Inventaris Bengkel

REST API untuk mencatat barang, kategori, supplier, pembelian, penjualan, dan mutasi stok bengkel. Backend juga menyediakan dashboard, laporan dan ekspor CSV, serta pencadangan dan pemulihan data untuk Admin.

## Menjalankan backend

1. Siapkan JDK 21, MySQL 8.0.16 atau lebih baru, dan database kosong `bengkel_inventory` dengan charset `utf8mb4`.
2. Gunakan [contoh konfigurasi](BackEndInventaris/.env.example) untuk mengisi environment proses Java, termasuk akses database, secret JWT, dan hash BCrypt untuk akun Admin awal. Langkah lengkap tersedia di [panduan konfigurasi backend](BackEndInventaris/README.md).
3. Dari root repositori, jalankan perintah berikut di PowerShell.

```powershell
cd BackEndInventaris
.\mvnw.cmd spring-boot:run
```

Flyway menyiapkan skema saat aplikasi dimulai. Alamat API bawaan adalah `http://localhost:8080`.

Untuk menguji backend, aktifkan Docker dan jalankan `.\mvnw.cmd verify` dari folder `BackEndInventaris`. Atur `MYSQL_PATH` dan `MYSQLDUMP_PATH` agar pengujian pencadangan dan pemulihan ikut berjalan.

## Dokumentasi

- [Client Java Swing](https://github.com/allaran12/Bengkel-Inventory-Client)
- [Kebutuhan produk](PRD.md) dan [panduan teknis](AGENTS.md)
- [Skenario dan hasil uji manual](UJI-MANUAL.md)
