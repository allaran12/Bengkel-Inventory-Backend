# Menjalankan Inventaris Bengkel

Paket distribusi berisi **Bengkel-Backend.jar**, **Bengkel-Client.jar**, dan dua peluncur **.cmd**. Gunakan Java 21 atau lebih baru untuk JAR dan MySQL 8.0.16 atau lebih baru untuk server. Backend dan client perlu diperbarui bersama karena formulir memakai kontrak API baru.

## Backend dari Terminal di macOS

Nyalakan MySQL lokal jika belum berjalan. Pastikan konfigurasi backend mengarah ke skema yang digunakan, misalnya **bengkel_inventory**. Untuk instalasi yang sudah memiliki data, buat cadangan database sebelum startup pertama. Flyway menerapkan perubahan versi 3 sampai 5 pada database versi 2.

Dari direktori yang berisi JAR, muat konfigurasi yang sudah disiapkan untuk backend. Untuk instalasi lokal macOS yang memakai konfigurasi di direktori pengguna, gunakan perintah berikut pada peluncuran pertama.

~~~bash
source "$HOME/.bengkel-inventory-backend/backend.env"
java -Duser.timezone=Asia/Jakarta -jar Bengkel-Backend.jar --setup-owner
~~~

Masukkan kata sandi baru dua kali di Terminal. Akun yang dibuat memakai nama **owner**. Startup berikutnya cukup memakai perintah yang sama tanpa opsi **--setup-owner**. Akun yang sudah ada tetap memakai kata sandi masing-masing. Untuk instalasi lain, atur variabel proses dari contoh konfigurasi backend. Opsi **BENGKEL_OWNER_PASSWORD_HASH** memungkinkan provisioning dari hash BCrypt jika server berjalan tanpa Terminal interaktif.

## Client dari NetBeans atau JAR

Untuk NetBeans, buka folder **Bengkel-Inventory-Client** sebagai proyek Maven lalu pilih **Run Project**. Kelas utamanya **com.bengkel.inventory.desktop.BengkelDesktopApp**. Untuk paket JAR, jalankan perintah berikut dari direktori paket.

~~~bash
java --enable-native-access=ALL-UNNAMED -jar Bengkel-Client.jar
~~~

Pada layar login, buka **Pengaturan server** jika alamat backend berbeda dari **http://localhost:8080**.

## Command Prompt dan .exe di Windows

1. Ekstrak paket JAR. Siapkan MySQL dan pastikan variabel proses backend dari **backend.env.example** terisi pada sesi Command Prompt. Masukkan nilai rahasia melalui konfigurasi lokal. Arahkan **MYSQLDUMP_PATH** dan **MYSQL_PATH** ke utilitas MySQL di server.
2. Jalankan **Jalankan-Backend.cmd --setup-owner** untuk menyiapkan Owner. Untuk startup biasa, gunakan **Jalankan-Backend.cmd**.
3. Jalankan **Jalankan-Client.cmd** di jendela kedua. Buka **Pengaturan server** jika perlu.
4. Untuk membuat peluncur **.exe** dengan Java runtime bawaan, gunakan JDK 21+ di Windows. Dari folder paket jalankan **.\package-windows.ps1** di PowerShell. Skrip menghasilkan folder **windows-build\windows\Bengkel-Client** dan arsip ZIP. Pertahankan seluruh isi folder saat membuka **Bengkel-Client.exe**. Untuk build dari repo client, jalankan **.\scripts\package-windows.ps1** dengan Maven terpasang. Hasilnya ada di **target\windows**.

## Alur transaksi

- Tambahkan supplier dan kategori aktif, lalu catat penerimaan dari menu **Pembelian**. Untuk barang atau modal satuan baru, pilih **Barcode baru**. Isi jumlah dan total grosir per baris sesuai tagihan supplier.
- Masuk sebagai Owner dan buka **Data Barang → Setujui** untuk barcode baru dari Admin. Gunakan tombol **Harga** untuk mengubah harga jual manual atau mengelola diskon. Kosongkan diskon dengan menonaktifkan **Pakai harga diskon** lalu simpan.
- Catat penjualan dan cocokkan total yang dikonfirmasi pelanggan sebelum menyimpan. Periksa **Dashboard**, **Laporan**, dan **Mutasi Stok** untuk menelusuri transaksi. Dashboard menunjukkan jumlah saldo dan transaksi yang perlu diperiksa.
- Cadangan skema V5 bisa dipulihkan oleh Owner. Jika cadangan berasal dari skema lama, pulihkan pada database terpisah lalu jalankan migrasi dan buat cadangan baru. Gunakan panduan keamanan operasional di repo backend untuk pengaturan hak akses database dan direktori cadangan.
