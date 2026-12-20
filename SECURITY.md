# Keamanan operasional Inventaris Bengkel

## Konfigurasi dan startup

Gunakan JDK 21, Maven, MySQL 8.0.16 atau lebih baru, serta utilitas Oracle MySQL untuk pencadangan. Backend memakai `127.0.0.1:8080` secara bawaan. Penggunaan melalui LAN memerlukan TLS dan firewall yang membatasi host client. Batas login menghitung maksimum 10 percobaan per menit per alamat koneksi. Pengguna perlu login kembali setelah pembaruan ini karena format token menyertakan issuer baru.

Gunakan [contoh environment](BackEndInventaris/.env.example) dan simpan nilai nyata di luar repositori atau sebagai file lokal berizin terbatas. Atur `APP_PROFILE=prod`, `SERVER_ADDRESS=127.0.0.1`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, dan `ADMIN_PASSWORD_HASH` di environment proses. Buat JWT secret acak Base64 minimal 32 byte dan hash BCrypt cost 12 dari kata sandi Admin unik. Nama akun awal adalah `admin`. Atur `JWT_BLACKLIST_FILE` ke disk persisten dengan akses tulis milik akun backend. Rotasi secret JWT mengakhiri sesi aktif.

    cd BackEndInventaris
    bash mvnw clean verify
    java -Duser.timezone=Asia/Jakarta -jar target/bengkel-inventory-backend-1.0.0-SNAPSHOT.jar

Di PowerShell, gunakan `.\mvnw.cmd clean verify` dan kutip argumen `"-Duser.timezone=Asia/Jakarta"`. Jalankan `mvn compile exec:java` dari root clone client. Pilih `http://localhost:8080` di layar Login untuk mode satu komputer. [Repo client Java Swing](https://github.com/allaran12/Bengkel-Inventory-Client)

## Akun database

Administrator MySQL membuat skema dan akun dari sesi pengelolaan terpisah. Isi placeholder kata sandi secara aman.

    CREATE DATABASE bengkel_inventory CHARACTER SET utf8mb4;
    CREATE USER 'bengkel_app'@'127.0.0.1' IDENTIFIED BY '<kata-sandi-unik>';
    GRANT SELECT, INSERT, UPDATE ON bengkel_inventory.* TO 'bengkel_app'@'127.0.0.1';

Atur akun migrasi terpisah yang memiliki hak DDL pada skema melalui `SPRING_FLYWAY_USER` dan `SPRING_FLYWAY_PASSWORD`. Jalur backup dan restore saat ini memakai kredensial datasource. Fitur tersebut memerlukan hak tambahan untuk membaca objek serta menulis dan membuat ulang objek yang ada di dump. Berikan hak pada skema aplikasi dan batasi operasi restore ke jendela pemeliharaan. Gunakan ACL Windows atau permission pemilik di POSIX untuk konfigurasi, blacklist, log, dan cadangan.

## Cadangan dan pemulihan

Tetapkan `BACKUP_DIR` di luar repositori. Batasi akses tulis ke akun backend dan administrator. Set `MYSQL_PATH` dan `MYSQLDUMP_PATH` ke executable Oracle MySQL yang sesuai. Buat cadangan harian sesuai operasional dan simpan salinan terpisah. Uji pemulihan rutin di database lain. Dump baru menyertakan penanda akhir dan melepas state GTID sumber. Dump lama yang memuat GTID perlu diperiksa di database terpisah sebelum dipakai. Aplikasi menerima file berformat dump dengan penanda awal dan akhir hingga 1 GiB. Pemeriksaan ini mengecek kelengkapan dasar. Pulihkan hanya dari file yang asal dan integritasnya sudah diverifikasi.

Hentikan penulis lain sebelum restore. Simpan cadangan yang telah diverifikasi, lakukan pemulihan melalui Owner, dan periksa saldo stok, total transaksi, serta audit sebelum membuka akses. Jika impor gagal, backend mencoba memulihkan cadangan pengaman sambil tetap memblokir permintaan API lain. Respons tetap melaporkan kegagalan impor dan menyebutkan nama cadangan pengaman. Jika pemulihan otomatis juga gagal atau proses backend berhenti, hentikan penggunaan. Pulihkan cadangan pengaman melalui proses pemeliharaan yang terkontrol lalu ulangi pemeriksaan data. Jika client mencapai batas waktu, periksa log backend untuk memastikan kedua proses impor sudah berakhir sebelum memulai pemulihan manual.

## Checklist rilis

- Jalankan integrasi MySQL 8 dengan Docker dan executable backup. Untuk uji tambahan tanpa Docker, gunakan skema baru `bengkel_test` di loopback, set `QA_DB_URL`, `QA_DB_USERNAME`, dan `QA_DB_PASSWORD`, lalu jalankan `bash mvnw -Dtest=LocalQaIntegrationTest test`. Tes mengubah dan memulihkan data. Tambahkan `QA_LOAD=true` untuk skenario kapasitas dengan 10.000 barang dan 100.000 mutasi sintetis.
- Uji Owner/Admin/Operator, sesi berakhir, backup/restore, dan alur Swing pada mesin target.
- Tinjau hasil pemindaian dependency, rotasi rahasia, dan kesenjangan verifikasi. [Laporan QA](QA_SECURITY_REPORT.md)
- Cadangkan database operasional sebelum memakai build baru dan siapkan prosedur penghentian penulis saat restore.
