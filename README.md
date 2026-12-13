# Backend Sistem Inventaris Bengkel

REST API untuk mencatat barang, kategori, supplier, pembelian, penjualan, dan mutasi stok bengkel. Backend juga menyediakan dashboard, laporan dan ekspor CSV, serta pencadangan dan pemulihan data untuk Admin.

## Persiapan

1. Siapkan JDK 21, MySQL 8.0.16 atau lebih baru, dan database kosong `bengkel_inventory` dengan charset `utf8mb4`.
2. Gunakan [contoh konfigurasi](BackEndInventaris/.env.example) untuk mengisi environment proses Java, termasuk akses database, secret JWT, dan hash BCrypt untuk akun Admin awal. Langkah lengkap tersedia di [panduan konfigurasi backend](BackEndInventaris/README.md).

## Menjalankan dari NetBeans 22

1. Buka **Tools → Java Platforms** di NetBeans. Jika JDK 21 belum terdaftar, klik **Add Platform** dan pilih folder instalasinya.
2. Pastikan MySQL berjalan. Atur `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, dan `ADMIN_PASSWORD_HASH` sebelum membuka NetBeans agar proses Java menerima konfigurasi tersebut. Jika Anda mengatur variabel melalui `$env:` di PowerShell, tutup NetBeans yang sedang berjalan dan buka kembali dari sesi PowerShell yang sama. Contoh berikut menggunakan lokasi instalasi bawaan di Windows.

   ```powershell
   & 'C:\Program Files\NetBeans-22\netbeans\bin\netbeans64.exe'
   ```

3. Pilih **File → Open Project**, lalu buka folder `BackEndInventaris` yang berisi `pom.xml`.
4. Pada panel **Projects**, buka **Source Packages → com.bengkel.inventory → BengkelInventoryApplication.java**. Klik kanan file tersebut dan pilih **Run File**.
5. Tunggu sampai log menunjukkan Spring Boot berjalan. Flyway menyiapkan skema dan backend melayani permintaan di `http://localhost:8080` secara bawaan. Jika `SERVER_PORT` diubah, gunakan port itu pada pengaturan koneksi client.

## Menjalankan dari terminal

Dari root repositori, jalankan perintah berikut di PowerShell dengan environment yang telah disiapkan.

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
