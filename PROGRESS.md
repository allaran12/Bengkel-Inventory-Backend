# Progress Sistem Inventaris Bengkel

Terakhir diperbarui: 10 Desember 2026

## Tahap selesai

- **Tahap 0/0b — keputusan dan penyelarasan dokumen:** selesai. PRD, AGENTS, dan DESIGN telah diselaraskan.
- **Tahap 1 — setup backend:** selesai. Backend Spring Boot, skema Flyway, konfigurasi, utilitas umum, exception handling, README, serta tes pondasi tersedia.
- **Tahap 2 — autentikasi:** selesai. Login/logout, JWT 8 jam, BCrypt, blacklist token persisten, proteksi role, dan audit login/logout tersedia.
- **Tahap 3 — pondasi client:** selesai. Client Swing memiliki tema, konfigurasi, API/auth client, session, utilitas, komponen dasar, LoginFrame, MainFrame, dan logout.
- **Fitur Kategori — backend dan client:** selesai. Backend GET/POST/PUT dengan pagination, pencarian, filter ACTIVE/INACTIVE/ALL, whitelist sorting, validasi nama unik case-insensitive, dan audit CREATE/UPDATE/STATUS_CHANGE. Client memiliki CategoryApi/DTO, tabel, pencarian/filter/sorting/pagination, dialog tambah/ubah, konfirmasi perubahan status, state loading/error/empty, notifikasi, dan menu sidebar.
- **Penyegaran UI shell:** selesai. Logo dari pengguna dipasang; sidebar dipersempit dan dirapikan dengan sudut membulat, ikon, dan tipografi lebih kecil. Username/avatar membuka drawer profil dari kanan; Pengaturan dipindah ke drawer dan label versi diganti tombol Keluar berikon.
- **Startup lokal:** backend berjalan di `localhost:8080` dan client terbaru terbuka di layar Masuk. Login Admin ke API dan GET kategori terautentikasi berhasil diverifikasi.
- **Tindak lanjut audit Tahap 0–3:** dua temuan tinggi telah ditangani: kredensial bootstrap tetap dihapus dari README dan blacklist logout dibuat persisten. Login kini memakai layout dua kolom, gambar inventaris di kiri, dan form di tengah sisi kanan.

## Keputusan penting

- **Stok awal:** barang dibuat dengan stok `0`; Admin mencatat stok fisik lewat Penyesuaian Stok dengan alasan yang mencantumkan stok awal. Catatan penyesuaian dan audit disimpan; mutasi stok dibuat jika jumlah berubah.
- **Cetak nota:** bukan bagian MVP; tombol cetak disembunyikan pada alur pembelian dan penjualan.
- **`namaSupplierTerakhir`:** disetujui sebagai field turunan dari pembelian terakhir barang; `null` jika belum pernah dibeli. Tidak menambah kolom database atau endpoint.
- **Endpoint di luar PRD:** endpoint pembatalan transaksi, pengelolaan pengguna, dan daftar file backup tidak dibuat pada MVP. Koreksi transaksi sementara melalui penyesuaian stok.
- **Autentikasi awal:** akun `admin` memakai hash BCrypt yang disediakan melalui environment saat deployment; password bootstrap dipilih administrator dan tidak disimpan di repository.
- **Blacklist JWT:** disimpan pada file persisten lokal (default `./logs/token-blacklist.txt`, dapat diatur melalui `JWT_BLACKLIST_FILE`); file harus berada pada disk persisten.

## File dan package utama yang sudah ada

### Backend — `BackEndInventaris`

- Build dan konfigurasi: `pom.xml`, `.env.example`, `.gitignore`, `README.md`, `src/main/resources/application*.yml`, `logback-spring.xml`.
- Database: `src/main/resources/db/migration/V1__init_schema.sql` dan `V2__seed_roles_admin.sql`.
- Root package: `com.bengkel.inventory`.
- Package utama: `config`, `security`, `common.response`, `common.enums`, `common.util`, `exception`, serta `module.auth`, `module.user`, `module.audit`, dan `module.category`.
- Modul bisnis lain sudah memiliki package penanda sesuai arsitektur, tetapi implementasi fiturnya belum dikerjakan.
- Tes: unit test utilitas/blacklist dan tes integrasi Testcontainers untuk schema serta autentikasi.

### Client — `SistemInventarisClient`

- Build/configuration: `pom.xml`, `.gitignore`, dan `src/main/resources/client.properties`.
- Root package: `com.bengkel.inventory.desktop`.
- Package utama: `api` (termasuk `CategoryApi`), `config`, `dto` (kontrak kategori dan halaman), `session`, `ui` (termasuk `ui.login`, `ui.component`, dan `ui.category`), dan `util`.
- Aset: tema FlatLaf, ikon, dan gambar inventaris `images/inventory-warehouse.jpg`.
- Tes: `ApiClientTest` dan `MoneyFormatterTest`.

## Hal yang belum selesai

- Fitur bisnis yang belum dikerjakan: Supplier, Barang, Pembelian, Penjualan, Penyesuaian & Mutasi Stok, Dashboard, Laporan, Backup & Pengaturan, lalu Review akhir.
- Sembilan tes integrasi backend yang bergantung pada Testcontainers (termasuk endpoint kategori) belum benar-benar berjalan karena Docker tidak tersedia. Verifikasi backend terbaru: 17 tes (8 lulus, 9 skipped, 0 gagal), `BUILD SUCCESS`.
- Kompilasi Java 21 berhasil untuk backend dan client. Tes client tidak dijalankan pada bagian UI ini.
- Client terbaru sudah diluncurkan kembali; jendela Masuk tampil. Kode UI shell dikompilasi, tetapi MainFrame setelah login belum bisa diperiksa visual dengan kontrol desktop pada sesi ini.
- Audit teknis masih mencatat item berprioritas lebih rendah untuk ditinjau: pemakaian `java.util.Date` pada JWT dan beberapa nilai warna/spacing UI yang belum terpusat pada token desain.
- Database lokal yang tersedia adalah MariaDB 10.4.32 dari XAMPP (bukan target MySQL 8). Migration memakai `utf8mb4_unicode_ci` untuk kompatibilitas MySQL 8/MariaDB; Flyway V1/V2 dan Hibernate validate berhasil pada instance ini.
- MariaDB menolak `CREATE USER` karena tabel privilege global dilaporkan korup; backend demo lokal sementara berjalan memakai root tanpa password. Environment rahasia hanya ditetapkan pada proses backend yang sedang berjalan dan tidak disimpan ke repository.
- Installer resmi MySQL 8.4.9 berhasil diunduh, tetapi pemasangan berdampingan memerlukan hak Administrator yang sesi ini tidak miliki.

## Urutan pengerjaan berikutnya

Tahap 1 setup backend → Tahap 2 autentikasi → Tahap 3 pondasi client → Kategori → Supplier → Barang → Pembelian → Penjualan → Penyesuaian & Mutasi Stok → Dashboard → Laporan → Backup & Pengaturan → Review akhir.

`PROGRESS.md` diperbarui pada akhir setiap tahap berikutnya.
