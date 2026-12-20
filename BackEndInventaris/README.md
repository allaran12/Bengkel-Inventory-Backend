# Backend Sistem Inventaris Bengkel

Backend memakai Java 21, Spring Boot 3.5.16, MySQL 8.0.16+, dan Flyway. Schema dibuat oleh Flyway; Hibernate hanya memvalidasinya (`ddl-auto=validate`).

Lihat [panduan keamanan operasional](../SECURITY.md) untuk pengaturan akun database, loopback, dan pemulihan.

## Persiapan database

1. Buat database kosong bernama `bengkel_inventory` dengan charset `utf8mb4`.
2. Siapkan MySQL 8.0.16 atau lebih baru dan akun database untuk aplikasi.
3. Salin `.env.example` menjadi `.env`, lalu ekspor variabelnya ke environment proses Java. Spring Boot tidak membaca file `.env` secara otomatis.
4. Isi `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, dan `ADMIN_PASSWORD_HASH`. Buat `JWT_SECRET` Base64 acak minimal 32 byte dan buat hash BCrypt dari password bootstrap unik yang dipilih administrator.
5. Pastikan MySQL dapat diakses. Saat aplikasi mulai, Flyway menjalankan migration sampai V5; `ddl-auto=validate` memeriksa skema setelah migration.

`ADMIN_PASSWORD_HASH` harus berupa hash BCrypt. Contoh membuat hash memakai JShell setelah dependency project tersedia:

```powershell
mvnw.cmd dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
$dependencyClasspath = (Get-Content target/classpath.txt -Raw).Trim()
jshell --class-path "target/classes;$dependencyClasspath"
```

Di prompt JShell:

```java
var encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12);
var password = System.console().readPassword("Password bootstrap: ");
encoder.encode(new String(password));
```

Pilih password bootstrap unik di prompt, lalu salin hanya hasil hash ke `ADMIN_PASSWORD_HASH`; jangan masukkan password tersebut ke file repository atau log. Akun awal memakai username `admin`. Simpan password bootstrap di password manager dan ganti kredensial/hash melalui proses administrasi deployment sesegera mungkin. Hash tidak disimpan dalam migration atau repository.

## Environment variable

| Variabel | Fungsi |
|---|---|
| `APP_PROFILE` | Profil Spring (`dev` atau `prod`), default `dev` |
| `DB_URL` | JDBC URL MySQL |
| `DB_USERNAME`, `DB_PASSWORD` | Kredensial database |
| `JWT_SECRET` | Secret JWT dalam Base64 minimal 256 bit |
| `SERVER_PORT` | Port HTTP, default `8080` |
| `BACKUP_DIR` | Direktori backup server |
| `MYSQLDUMP_PATH`, `MYSQL_PATH` | Lokasi executable utilitas MySQL |
| `BENGKEL_OWNER_PASSWORD_HASH` | Hash BCrypt opsional untuk membuat Owner pertama saat startup |
| `ADMIN_PASSWORD_HASH` | Hash BCrypt password awal Admin untuk Flyway V2 |
| `JWT_BLACKLIST_FILE` | Lokasi file blacklist token yang bertahan setelah restart, default `./logs/token-blacklist.txt` |

## Menjalankan dari NetBeans 22

1. Instal JDK 21 dan pastikan environment variable di atas tersedia pada proses NetBeans. Wrapper Maven (`mvnw.cmd`) mengunduh versi Maven yang ditetapkan proyek.
2. Buka `BackEndInventaris` sebagai Maven project.
3. Pastikan MySQL aktif dan database dapat diakses.
4. Jalankan `com.bengkel.inventory.BengkelInventoryApplication` dengan profil `dev`.

Build dan verifikasi dari terminal:

```powershell
mvnw.cmd verify
```

Tes integrasi memakai Testcontainers dan membutuhkan Docker yang aktif. Atur juga `MYSQLDUMP_PATH` dan `MYSQL_PATH` sebelum menjalankan `verify` agar tes cadangan dan pemulihan dengan executable sungguhan ikut berjalan.

## Contoh autentikasi

Login mengembalikan `data.accessToken` dengan masa berlaku 28.800 detik. Gunakan token itu sebagai Bearer token:

```bash
read -s ADMIN_PASSWORD
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d "{\"username\":\"admin\",\"password\":\"$ADMIN_PASSWORD\"}"
unset ADMIN_PASSWORD
```

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer $TOKEN"
```

Logout menambahkan ID token ke file blacklist lokal sampai token kedaluwarsa; token itu akan menerima 401 pada request berikutnya dan tetap ditolak setelah backend restart. Simpan file ini pada disk persisten dan batasi aksesnya ke akun service backend.

## Cadangan dan pemulihan database

Isi `MYSQLDUMP_PATH` dan `MYSQL_PATH` dengan executable yang sesuai dengan server database. Di Windows dengan XAMPP, contohnya `C:\xampp\mysql\bin\mysqldump.exe` dan `C:\xampp\mysql\bin\mysql.exe`. Gunakan `DB_URL` yang menunjuk satu host dan satu database. Akun database memerlukan akses untuk membaca tabel, trigger, dan routine saat pencadangan serta membuat ulang objek dan mengisi data saat pemulihan.

Gunakan `BACKUP_DIR` di luar repositori. Batasi akses tulisnya ke akun backend dan administrator server karena file SQL memuat seluruh data aplikasi. Simpan cadangan dari database dan versi skema yang sama. Minta pengguna lain menghentikan transaksi selama pemulihan. Uji pemulihan di database terpisah terlebih dahulu.

Gunakan token Admin atau Owner untuk membuat cadangan. Gunakan token Owner di `OWNER_TOKEN` serta `data.filename` untuk pemulihan skema V5.

```bash
curl -X POST http://localhost:8080/api/backups \
  -H "Authorization: Bearer $TOKEN"

curl -X POST http://localhost:8080/api/backups/restore \
  -H "Authorization: Bearer $OWNER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"filename":"bengkel_inventory_20261212_080000.sql"}'
```

Pemulihan membuat cadangan pengaman sebelum mengimpor SQL. MySQL dapat menerapkan sebagian perubahan jika impor gagal karena perubahan skema tidak bisa dibatalkan sebagai satu transaksi. Jika itu terjadi, periksa log dan gunakan nama cadangan pengaman dari pesan error.

Selama pemulihan, permintaan API lain ke instans backend yang sama menerima HTTP 409 `CONCURRENT_UPDATE`. Jika ada permintaan API yang masih berjalan, pemulihan ditolak sebelum cadangan pengaman dibuat. Bila database juga dipakai instans backend lain atau program yang menulis langsung ke MySQL, hentikan akses tersebut sebelum pemulihan.
