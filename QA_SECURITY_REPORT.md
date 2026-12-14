# Laporan QA dan keamanan Inventaris Bengkel

## Ringkasan eksekutif

**Status rilis: Belum.** QA lanjutan menggunakan Oracle MySQL 8.0.46 lokal dengan data sintetis. Backend memulihkan cadangan pengaman secara otomatis ketika impor gagal. Verifikasi di Windows dan penanganan advisory Spring masih terbuka. Pemulihan manual tetap diperlukan bila MySQL tidak tersedia untuk percobaan pemulihan atau bila proses backend berhenti sebelum percobaan tersebut selesai.

Register mencatat **3 Critical, 4 High, 6 Medium, dan 1 Low**. Tingkat pada register merangkum kelompok temuan. Advisory individual dan status perbaikan tercantum di bawah.

## Register temuan

| ID | Tingkat | Area | Deskripsi dan bukti | Dampak | Perbaikan | Status dan cara verifikasi |
|---|---|---|---|---|---|---|
| C01 | Critical | Tomcat | OSV mendeteksi 7 advisory pada 10.1.55, termasuk 5 Critical. `BackEndInventaris/pom.xml:23` | Versi runtime terdampak | Pin Tomcat 10.1.59 | Ditutup berdasarkan kueri OSV ulang dan build. |
| C02 | Critical | Spring MVC | CVE-2026-47890 dan CVE-2026-47884 pada 6.2.19. Pencarian kode tidak menemukan fitur render fragmen SSE atau `XsltView`. | Potensi paparan jika fitur itu dipakai | Belum ada patch publik 6.2.x. Range 7.x punya patch 7.0.9 | Terbuka pada tingkat dependency. Verifikasi kode dan advisory resmi. |
| C03 | Critical | Integritas restore | MySQL dapat menerapkan DDL parsial bila impor gagal. Uji awal di MySQL 8.0.46 kehilangan satu kategori yang dibuat sebelum impor gagal. | Database bisa berhenti dalam keadaan parsial | `BackupServiceImpl` mengimpor kembali cadangan pengaman selama kunci restore masih aktif; CLI berhenti ketika koneksi terputus. | Jalur kegagalan impor memiliki pemulihan otomatis. Prosedur pemulihan manual mencakup kegagalan kedua dan penghentian backend. |
| H01 | High | Autentikasi | Jalur login awal langsung memanggil layanan autentikasi | Percobaan login tak dibatasi | 10 percobaan dalam satu menit per alamat koneksi, HTTP 429. Respons kredensial gagal tetap generik | Diperbaiki. `LoginRateLimiterTest` memverifikasi batas, isolasi alamat dan pemulihan setelah jendela berakhir. |
| H02 | High | Token | Parser awal memakai verifikasi tanda tangan dengan key tanpa issuer dan pemeriksaan klaim wajib. `JwtTokenProvider.java:52` | Validasi kontrak sesi kurang ketat | HS256, issuer, subject, jti, dan expiry diperiksa | Diperbaiki. Login, parsing server, akses, dan invalidasi logout diuji dengan JWT dari API. Matriks token tidak lengkap. |
| H03 | High | Persediaan | Edit master dan perubahan status sebelumnya membaca produk melalui metode tanpa kunci, sedangkan transaksi stok memakai lock baris. `ProductServiceImpl.java:108` | Pembaruan bersamaan berpotensi memakai state lama | Kedua jalur tulis memakai lock produk yang sama | Diperbaiki. Unit test memverifikasi repository terkunci. Rangkaian paralel penjualan menguji invariant, sedangkan interleaving khusus edit master belum direproduksi. |
| H04 | High | Jackson | OSV mendeteksi 11 advisory pada Jackson backend 2.21.4, termasuk 5 High | Runtime parser dan pemetaan terdampak | Pin BOM 2.21.7 | Ditutup untuk advisory yang ditemukan, berdasarkan kueri OSV ulang. |
| M01 | Medium | Konfigurasi | Datasource memiliki default root dan server sebelumnya tanpa alamat bind eksplisit. Profil dev mencatat nilai bind SQL | Konfigurasi awal terlalu longgar | Kredensial wajib melalui env, bind loopback, metadata error dibatasi, tracing nilai bind dimatikan | Diperbaiki. Startup dengan env eksplisit lulus. JAR produksi berhenti ketika `JWT_SECRET` kosong atau konfigurasi datasource tidak tersedia. |
| M02 | Medium | Validasi | Jackson sebelumnya menerima float untuk field integral | Jumlah pecahan bisa terpotong saat parsing | Matikan coercion float ke integer. Login menerima JSON dan memeriksa batas byte BCrypt | Diperbaiki. Uji MySQL HTTP mengonfirmasi jumlah 2,5 menghasilkan 400. |
| M03 | Medium | Ekspor | Serializer CSV sebelumnya mengubah nilai ke string dahulu dan memperlakukan angka negatif sebagai teks | Hasil ekspor bisa mengubah tipe nilai serta kurang konsisten antar modul | Serializer bersama mempertahankan numerik, mengutip teks, dan memberi prefix literal saat diperlukan | Diperbaiki. `CsvFieldTest` menguji angka negatif, Unicode, kutip, newline dan karakter kontrol awal. |
| M04 | Medium | Backup | Uji pengembangan sebelumnya menemukan konflik GTID saat restore MySQL 9.7. Pemeriksaan awal hanya mengecek ukuran nonnol | Restore valid dapat gagal atau menerima berkas yang kelengkapannya belum diperiksa | Tambahkan opsi dump GTID OFF dan validasi penanda awal, akhir serta batas 1 GiB | Diperbaiki untuk Oracle MySQL. `BackupEndpointTest` menolak berkas teks biasa sebelum menjalankan proses. Restore normal lulus pada `bengkel_test`. |
| M05 | Medium | Client | Komponen Swing menerima teks dinamis pada renderer, tooltip dan dialog. Login membentuk salinan kata sandi sebagai `String` | Tampilan markup dan masa hidup kredensial tidak perlu | Perlakukan teks sebagai literal pada jalur yang diperiksa, redaksi `toString`, kosongkan buffer `char[]` setelah request | Diperbaiki pada jalur terkait. `PlainTextTest` memeriksa label dan renderer. Serialisasi HTTP tetap membuat representasi permintaan sesaat. |
| M06 | Medium | Ekspor dan kapasitas | Jalur ekspor masih membangun kumpulan baris serta string CSV di memori. Ekspor mutasi juga memicu pemuatan relasi barang per hasil. | Waktu dan penggunaan memori tumbuh seiring jumlah baris | Daftar dan ekspor mutasi memuat relasi yang dibutuhkan dalam query utama. Ekspor merender setiap DTO langsung ke CSV. | Uji 10.000 barang dan 100.000 mutasi dijalankan. Streaming, memori puncak, dan kapasitas beban berulang masih terbuka. |
| L01 | Low | UI Operator | Halaman dan aksi khusus Admin masih dapat dicapai dari widget walaupun API membatasi akses | Operator mendapat aksi tidak relevan atau 403 | Batasi halaman yang dibuat dan dibuka. Barang dan dashboard Operator hanya memuat kontrol yang tersedia bagi role tersebut | Diperbaiki melalui pemisahan tampilan. API Operator mendapat 403 untuk backup. |

## Hasil fase 0–6

| Fase | Status | Bukti dan batas verifikasi |
|---|---|---|
| 0 — Baseline | Sebagian | Backend `bash mvnw -B clean verify` lulus dalam 13,287 s, dengan 26 lulus dan 40 tes Docker dilewati. Client `mvn -B clean verify` lulus dalam 8,420 s, 10 lulus. Inventaris endpoint dan dependency selesai. Tidak ada wrapper Maven pada proyek client. |
| 1 — Statis | Sebagian | Review source, konfigurasi, DDL, jalur lock dan ekspor. Gitleaks 8.30.1 memindai 37 commit dari seluruh ref Git. Satu kecocokan `generic-api-key` berasal dari diagram arsitektur pada `PRD.md:306` dan diklasifikasikan sebagai positif palsu. Tidak ada kredensial yang teridentifikasi oleh pemindaian itu. SpotBugs 4.9.3.0 gagal pada JDK 25 karena class file major 69. PMD dan Checkstyle belum dijalankan. |
| 2 — Fungsional | Sebagian | `LocalQaIntegrationTest` menjalankan login, pemeriksaan akses, master data, pembelian, penjualan, penyesuaian, backup, restore, dan logout di MySQL 8.0.46. Suite integrasi lama dijalankan dengan koneksi ke instance native yang terisolasi. Seluruh matriks user nonaktif, klaim JWT, dan batas tanggal masih memerlukan pengujian khusus. |
| 3 — Konkurensi | Sebagian | Dua penjualan stok terbatas menghasilkan satu 201 dan satu 400. Dua puluh penjualan berikutnya masing-masing menghasilkan 201. SQL menguji stok negatif, saldo vs mutasi, jumlah detail pembelian/penjualan dan sumber mutasi. Uji tambahan menjalankan penjualan dan penyesuaian stok paralel pada barang yang sama. Pemutusan koneksi di tengah transaksi bisnis dan klik ganda masih membutuhkan verifikasi khusus. |
| 4 — Backend | Sebagian | Baseline dan pemindaian ulang OSV selesai. Token, role backup, batas login, validasi dump, parameter valid, bind loopback dan opsi Jackson ditinjau. Pemulihan cadangan pengaman setelah impor terputus diverifikasi dengan MySQL 8.0.46. Masih ada celah pengujian untuk limit ukuran seluruh request dan kombinasi klaim/token gagal. |
| 5 — Client | Sebagian | 11 tes client lulus. Swing terhubung ke backend uji, membuka login, semua menu Admin dan tampilan Operator baca-saja pada 1280×720/100%, 1366×768/100%, 1920×1080/125% dan 150% dengan skala FlatLaf macOS. Pemeriksaan native Windows, 50 siklus buka-tutup dan dialog operasional lengkap belum selesai. |
| 6 — Operasional | Sebagian | JAR backend dan client dibuat. MySQL dan backend sementara memakai loopback. Proses produksi di lingkungan kosong berhenti karena `JWT_SECRET` wajib. Setelah hanya JWT diisi, startup berhenti dengan pesan URL JDBC. Pemulihan saat server/DB mati penuh dan kapasitas maksimum masih memerlukan verifikasi. [Panduan keamanan operasional](SECURITY.md) |

### Perintah verifikasi

- Backend `cd BackEndInventaris && bash mvnw -B -Duser.timezone=Asia/Jakarta clean verify` dengan env MySQL native dan `QA_LOAD=true`. Hasil 71 terdeteksi, 31 lulus, 40 dilewati karena Testcontainers memerlukan Docker, 0 gagal. Uji opt-in berjalan dalam build ini.
- Client `mvn -B clean verify` dari root proyek Maven. Hasil 11 lulus, 0 dilewati, 0 gagal. [Repo client Java Swing](https://github.com/allaran12/Bengkel-Inventory-Client)
- MySQL terisolasi `bash mvnw -B -Duser.timezone=Asia/Jakarta -Dtest=LocalQaIntegrationTest test`. Isi env sesuai [panduan pengujian](SECURITY.md). Set `QA_LOAD=true` untuk menyertakan fixture kapasitas.
- Suite MySQL 8.0.46 native `bash mvnw -B -Duser.timezone=Asia/Jakarta clean verify` pada salinan sementara backend. Hasil 71 lulus, 0 dilewati, 0 gagal. Untuk tujuh kelas integrasi berbasis Docker, salinan menggunakan JDBC loopback ke skema uji baru per kelas dan melepas anotasi Testcontainers. Isi skenario dan assertion dipertahankan. Jalur orkestrasi Docker dan image 8.0.36 masih memerlukan verifikasi tersendiri.
- Startup tanpa konfigurasi `env -i APP_PROFILE=prod "$JAVA_BIN" -jar "$BACKEND_JAR" --server.port=0`. Ulangi dengan `JWT_SECRET` sintetis untuk memeriksa kegagalan datasource. Kedua proses keluar dengan status gagal sebelum membuka listener.
- Pemindaian riwayat `gitleaks git . --log-opts='--all' --redact=100 --report-format=json --report-path="$REPORT_PATH"`.
- Inventaris runtime `mvn -B dependency:tree -Dscope=runtime` di kedua modul. Kueri OSV `POST https://api.osv.dev/v1/querybatch` dengan koordinat publik Maven dan versi. Severity serta versi patch diverifikasi melalui GitHub Advisory Database.
- Scan tambahan `mvn -B org.owasp:dependency-check-maven:12.1.0:check -DautoUpdate=false` gagal karena basis data advisory lokal kosong. `mvn -B com.github.spotbugs:spotbugs-maven-plugin:4.9.3.0:check` gagal pada major 69.
- Pemeriksaan whitespace `git diff --check feature/ui-refresh...HEAD`.

### Bukti invarian

Pada skenario penjualan paralel, MySQL menghasilkan **21 penjualan, 23 mutasi, stok akhir 0, dan 0 selisih**. Dua permintaan paralel pertama masing-masing menjual 5 unit dari stok 5. Setelah penyesuaian ke 20, dua puluh permintaan paralel masing-masing menjual satu unit. Pada uji penjualan dan penyesuaian pada barang yang sama, kedua permintaan menghasilkan `201`. Dua pengulangan menghasilkan stok akhir 5 dan 8 sesuai urutan transaksi, masing-masing sama dengan saldo mutasi. Query invariant tersedia di `LocalQaIntegrationTest.java`.

Uji putus koneksi menunggu CLI selesai menerapkan dump lama lalu menghentikan sesi impor tersebut. Kategori baru sempat hilang dan API menolak pembacaan dengan `409`. Pemulihan otomatis mengembalikan kategori dan akses baca. Impor asli dilaporkan gagal dengan `500` beserta nama cadangan pengaman. `BackupEndpointTest` juga memverifikasi respons dan retensi berkas saat percobaan pemulihan kedua gagal.

Dengan `QA_LOAD=true`, ditambahkan 10.000 barang dan 100.000 mutasi sintetis. Pada macOS dengan MySQL 8.0.46, ekspor 100.024 baris termasuk header memerlukan 41,8 dan 52 detik pada dua pengujian awal. Setelah pemuatan relasi digabung ke query utama, pengujian akhir mencatat 9,2 detik untuk ekspor, 163 ms untuk daftar barang, 196 ms untuk dashboard, 233 ms untuk laporan stok, dan 1.317 ms untuk daftar mutasi. Angka berasal dari pengujian lokal tanpa kontrol beban mesin. Penggunaan memori puncak dan kapasitas produksi belum diukur.

### Dependency runtime

| Dependency | Baseline | Keputusan |
|---|---|---|
| Tomcat embedded | 10.1.55. CVE-2026-55956, 65905, 65637, 65182, 68525, 53404, 55276 | 10.1.59. Kueri ulang bersih untuk advisory baseline. |
| Jackson backend | 2.21.4. CVE-2026-89425, 89407, 59889, 54515, 91777, 83557, 68497, 77310, 19032, 91776, serta GHSA-mhm7-754m-9p8w | BOM 2.21.7. Kueri ulang bersih untuk advisory baseline. |
| Log4j API | 2.24.3. CVE-2026-49844 | 2.25.5 dalam lini 2.x. Kueri ulang bersih untuk advisory baseline. |
| Spring Web dan MVC | 6.2.19. CVE-2026-59281, 47890, 47884 | Ketiganya masih terdeteksi. Pemeriksaan kode tidak menemukan EscapedErrors, render fragmen SSE, atau XsltView. Patch publik yang ditemukan berada di lini 7.x. |

Hasil OSV ulang mencakup 81 koordinat runtime unik dan masih mengembalikan tiga advisory Spring di atas. Keluaran ini merefleksikan cakupan dan waktu kueri OSV.

## Endpoint aktual vs PRD §21

Hasil inventaris menemukan 30 pasangan method dan path dengan selisih kosong. Uji HTTP lokal memeriksa 29 endpoint yang membutuhkan autentikasi dan semuanya merespons 401 ketika dipanggil tanpa token.

~~~~text
POST /api/auth/login
POST /api/auth/logout
POST /api/backups
POST /api/backups/restore
GET /api/categories
POST /api/categories
PUT /api/categories/{id}
GET /api/dashboard/summary
GET /api/price-histories
GET /api/products
POST /api/products
GET /api/products/{id}
PUT /api/products/{id}
PATCH /api/products/{id}/status
GET /api/purchases
POST /api/purchases
GET /api/purchases/{id}
GET /api/reports/profit
GET /api/reports/purchases
GET /api/reports/sales
GET /api/reports/stock
GET /api/sales
POST /api/sales
GET /api/sales/{id}
GET /api/stock-adjustments
POST /api/stock-adjustments
GET /api/stock-movements
GET /api/suppliers
POST /api/suppliers
PUT /api/suppliers/{id}
~~~~

## Tindakan operasional dan batas produk

Cadangkan skema operasional melalui administrator sebelum deploy. Gunakan akun database khusus dengan izin minimum, file konfigurasi serta cadangan berizin terbatas, loopback untuk penggunaan satu komputer, dan firewall/TLS bila melalui LAN. Kelola rotasi JWT secret dan kata sandi Admin sesuai siklus pemeliharaan. Pengguna harus login ulang setelah deploy versi token ini. Latih pemulihan manual ketika percobaan otomatis gagal dan periksa integritas sebelum membuka kembali akses. [Panduan keamanan](SECURITY.md)

[Menunggu PRD] Endpoint pembatalan transaksi, pengelolaan akun, daftar cadangan, serta deduplikasi transaksi lintas client dengan perubahan kontrak bisnis.
