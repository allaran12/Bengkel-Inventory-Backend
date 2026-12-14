# Laporan QA dan keamanan Inventaris Bengkel

## Ringkasan eksekutif

**Status rilis: Belum.** Build kedua modul lulus dengan JDK 25. Maven memberi peringatan agent Mockito di backend dan Flyway memberi peringatan karena MySQL 9.7 lebih baru daripada versi yang telah diuji oleh Flyway. Uji MySQL terisolasi memverifikasi transaksi paralel, keseimbangan stok dan mutasi, serta restore normal. Rilis masih memerlukan suite MySQL 8 lengkap, uji pemulihan ketika impor berhenti di tengah, dan penanganan advisory Spring pada lini yang didukung atau penerimaan risiko yang terdokumentasi.

Register mencatat **3 Critical, 4 High, 6 Medium, dan 1 Low**. Satu kelompok Critical ditutup dengan patch. Dua kelompok Critical masih dicatat, termasuk satu kelompok advisory Spring MVC dengan fitur terdampak yang tidak ditemukan pada aplikasi REST ini. Tingkat pada register merangkum kelompok temuan. Jumlah advisory individual tercantum di bawah.

## Register temuan

| ID | Tingkat | Area | Deskripsi dan bukti | Dampak | Perbaikan | Status dan cara verifikasi |
|---|---|---|---|---|---|---|
| C01 | Critical | Tomcat | OSV mendeteksi 7 advisory pada 10.1.55, termasuk 5 Critical. `BackEndInventaris/pom.xml:23` | Versi runtime terdampak | Pin Tomcat 10.1.59 | Ditutup berdasarkan kueri OSV ulang dan build. |
| C02 | Critical | Spring MVC | CVE-2026-47890 dan CVE-2026-47884 pada 6.2.19. Pencarian kode tidak menemukan fitur render fragmen SSE atau `XsltView`. | Potensi paparan jika fitur itu dipakai | Belum ada patch publik 6.2.x. Range 7.x punya patch 7.0.9 | Terbuka pada tingkat dependency. Verifikasi kode dan advisory resmi. |
| C03 | Critical | Integritas restore | MySQL dapat menerapkan DDL parsial bila impor gagal. `BackupServiceImpl.java:74` | Database bisa berhenti dalam keadaan parsial | Cadangan pengaman dan kunci restore tetap digunakan. Prosedur pemulihan dan penghentian penulis didokumentasikan | Terbuka. Uji nyata untuk kegagalan di tengah impor dan pemulihan penuh masih diperlukan. |
| H01 | High | Autentikasi | Jalur login awal langsung memanggil layanan autentikasi | Percobaan login tak dibatasi | 10 percobaan dalam satu menit per alamat koneksi, HTTP 429. Respons kredensial gagal tetap generik | Diperbaiki. `LoginRateLimiterTest` memverifikasi batas, isolasi alamat dan pemulihan setelah jendela berakhir. |
| H02 | High | Token | Parser awal memakai verifikasi tanda tangan dengan key tanpa issuer dan pemeriksaan klaim wajib. `JwtTokenProvider.java:52` | Validasi kontrak sesi kurang ketat | HS256, issuer, subject, jti, dan expiry diperiksa | Diperbaiki. Login, parsing server, akses, dan invalidasi logout diuji dengan JWT dari API. Matriks token tidak lengkap. |
| H03 | High | Persediaan | Edit master dan perubahan status sebelumnya membaca produk melalui metode tanpa kunci, sedangkan transaksi stok memakai lock baris. `ProductServiceImpl.java:108` | Pembaruan bersamaan berpotensi memakai state lama | Kedua jalur tulis memakai lock produk yang sama | Diperbaiki. Unit test memverifikasi repository terkunci. Rangkaian paralel penjualan menguji invariant, sedangkan interleaving khusus edit master belum direproduksi. |
| H04 | High | Jackson | OSV mendeteksi 11 advisory pada Jackson backend 2.21.4, termasuk 5 High | Runtime parser dan pemetaan terdampak | Pin BOM 2.21.7 | Ditutup untuk advisory yang ditemukan, berdasarkan kueri OSV ulang. |
| M01 | Medium | Konfigurasi | Datasource memiliki default root dan server sebelumnya tanpa alamat bind eksplisit. Profil dev mencatat nilai bind SQL | Konfigurasi awal terlalu longgar | Kredensial wajib melalui env, bind loopback, metadata error dibatasi, tracing nilai bind dimatikan | Diperbaiki pada konfigurasi. Startup dengan env eksplisit lulus. Baseline dari repo tanpa env belum diuji ulang sebagai service lengkap. |
| M02 | Medium | Validasi | Jackson sebelumnya menerima float untuk field integral | Jumlah pecahan bisa terpotong saat parsing | Matikan coercion float ke integer. Login menerima JSON dan memeriksa batas byte BCrypt | Diperbaiki. Uji MySQL HTTP mengonfirmasi jumlah 2,5 menghasilkan 400. |
| M03 | Medium | Ekspor | Serializer CSV sebelumnya mengubah nilai ke string dahulu dan memperlakukan angka negatif sebagai teks | Hasil ekspor bisa mengubah tipe nilai serta kurang konsisten antar modul | Serializer bersama mempertahankan numerik, mengutip teks, dan memberi prefix literal saat diperlukan | Diperbaiki. `CsvFieldTest` menguji angka negatif, Unicode, kutip, newline dan karakter kontrol awal. |
| M04 | Medium | Backup | Uji pengembangan sebelumnya menemukan konflik GTID saat restore MySQL 9.7. Pemeriksaan awal hanya mengecek ukuran nonnol | Restore valid dapat gagal atau menerima berkas yang kelengkapannya belum diperiksa | Tambahkan opsi dump GTID OFF dan validasi penanda awal, akhir serta batas 1 GiB | Diperbaiki untuk Oracle MySQL. `BackupEndpointTest` menolak berkas teks biasa sebelum menjalankan proses. Restore normal lulus pada `bengkel_test`. |
| M05 | Medium | Client | Komponen Swing menerima teks dinamis pada renderer, tooltip dan dialog. Login membentuk salinan kata sandi sebagai `String` | Tampilan markup dan masa hidup kredensial tidak perlu | Perlakukan teks sebagai literal pada jalur yang diperiksa, redaksi `toString`, kosongkan buffer `char[]` setelah request | Diperbaiki pada jalur terkait. `PlainTextTest` memeriksa label dan renderer. Serialisasi HTTP tetap membuat representasi permintaan sesaat. |
| M06 | Medium | Ekspor dan kapasitas | Jalur ekspor masih membangun kumpulan baris serta string CSV di memori. `ReportServiceImpl.java:65` | Penggunaan memori tumbuh seiring jumlah baris | Pengujian kapasitas dan perbaikan streaming masih terbuka | Terbuka untuk streaming. Uji 10.000 barang dan 100.000 mutasi tambahan lulus. Memori puncak dan beban berulang belum diukur. |
| L01 | Low | UI Operator | Halaman dan aksi khusus Admin masih dapat dicapai dari widget walaupun API membatasi akses | Operator mendapat aksi tidak relevan atau 403 | Batasi halaman yang dibuat dan dibuka. Barang dan dashboard Operator hanya memuat kontrol yang tersedia bagi role tersebut | Diperbaiki melalui pemisahan tampilan. API Operator mendapat 403 untuk backup. |

## Hasil fase 0–6

| Fase | Status | Bukti dan batas verifikasi |
|---|---|---|
| 0 — Baseline | Sebagian | Backend `bash mvnw -B clean verify` lulus dalam 13,287 s, dengan 26 lulus dan 40 tes Docker dilewati. Client `mvn -B clean verify` lulus dalam 8,420 s, 10 lulus. Inventaris endpoint dan dependency selesai. Tidak ada wrapper Maven pada proyek client. |
| 1 — Statis | Sebagian | Pemeriksaan source, konfigurasi, DDL, jalur lock, ekspor dan riwayat perubahan konfigurasi dilakukan. Pemindaian pola riwayat pada file konfigurasi/migrasi tidak menemukan kandidat kredensial konkret. Ini bukan attestasi seluruh objek Git. SpotBugs 4.9.3.0 gagal pada runtime JDK 25 karena class file major 69. PMD dan Checkstyle tidak dijalankan. |
| 2 — Fungsional | Sebagian | `LocalQaIntegrationTest` menjalankan login, daftar akses, master data, pembelian, penjualan, penyesuaian, backup, restore dan logout di MySQL 9.7. Skenario negatif meliputi autentikasi salah, Operator backup, jumlah pecahan, stok tidak cukup dan berkas teks ditolak sebelum impor. Seluruh matriks filter, tanggal batas, CSV besar dan user nonaktif belum dijalankan ulang. |
| 3 — Konkurensi | Sebagian | Dua penjualan stok terbatas menghasilkan satu 201 dan satu 400. Dua puluh penjualan berikutnya masing-masing menghasilkan 201. SQL menguji stok negatif, saldo vs mutasi, jumlah detail pembelian/penjualan dan sumber mutasi. Penjualan beriringan dengan penyesuaian, pemutusan koneksi di tengah transaksi dan klik ganda masih membutuhkan verifikasi khusus. |
| 4 — Backend | Sebagian | Baseline dan pemindaian ulang OSV selesai. Token, role backup, batas login, validasi dump, parameter valid, bind loopback dan opsi Jackson ditinjau. Reproduksi eksploit dan simulasi serangan aktif tidak termasuk verifikasi. Ada celah pengujian untuk limit ukuran seluruh request, kombinasi klaim/token gagal, serta kegagalan restore parsial. |
| 5 — Client | Sebagian | 11 tes client lulus. Swing terhubung ke backend uji, membuka login, semua menu Admin dan tampilan Operator baca-saja pada 1280×720/100%, 1366×768/100%, 1920×1080/125% dan 150% dengan skala FlatLaf macOS. Pemeriksaan native Windows, 50 siklus buka-tutup dan dialog operasional lengkap belum selesai. |
| 6 — Operasional | Sebagian | JAR backend dan client dibuat. MySQL dan backend sementara memakai loopback. Dokumen [keamanan operasional](SECURITY.md) mencakup env wajib, akun database, TLS LAN, zona waktu, backup dan pemulihan. Uji dataset besar lulus pada satu proses lokal. Pemulihan saat server/DB terputus dan kapasitas maksimum belum dibuktikan. |

### Perintah verifikasi

- Backend `cd BackEndInventaris && bash mvnw -B clean verify`. Hasil 70 terdeteksi, 29 lulus, 41 dilewati, 0 gagal. Sebanyak 40 memerlukan Docker. Satu tes opt-in dijalankan terpisah dan lulus.
- Client `cd SistemInventarisClient && mvn -B clean verify`. Hasil 11 lulus dan 0 dilewati.
- MySQL terisolasi `bash mvnw -B -Duser.timezone=Asia/Jakarta -Dtest=LocalQaIntegrationTest test`. Isi env sesuai [panduan pengujian](SECURITY.md). Set `QA_LOAD=true` untuk menyertakan fixture kapasitas.
- Inventaris runtime `mvn -B dependency:tree -Dscope=runtime` di kedua modul. Kueri OSV `POST https://api.osv.dev/v1/querybatch` dengan koordinat publik Maven dan versi. Severity serta versi patch diverifikasi melalui GitHub Advisory Database.
- Scan tambahan `mvn -B org.owasp:dependency-check-maven:12.1.0:check -DautoUpdate=false` gagal karena basis data advisory lokal kosong. `mvn -B com.github.spotbugs:spotbugs-maven-plugin:4.9.3.0:check` gagal pada major 69.
- Pemeriksaan whitespace `git diff --check feature/ui-refresh...HEAD`.

### Bukti invarian

MySQL terisolasi menghasilkan **21 penjualan, 23 mutasi, stok akhir 0, dan 0 selisih** pada kasus yang dijalankan. Dua permintaan paralel pertama memakai stok 5 dengan jumlah 5 masing-masing. Setelah penyesuaian ke 20, dua puluh permintaan paralel masing-masing menjual satu unit. Restore mengembalikan kondisi yang dicadangkan sebelum mutasi berikutnya. Query invariant tersedia di `LocalQaIntegrationTest.java`.

Dengan `QA_LOAD=true`, 10.000 barang dan 100.000 mutasi sintetis ditambahkan setelah pemeriksaan invariant. Waktu respons dalam satu pengukuran di macOS/MySQL 9.7 adalah daftar barang 46 ms, dashboard 52 ms, laporan stok 27 ms, daftar mutasi 93 ms, dan CSV mutasi 5.580 ms. CSV memuat 100.024 baris termasuk header dan 23 mutasi dari skenario transaksi. Ini pengukuran tunggal tanpa evaluasi memori puncak, sehingga belum menjadi ukuran kapasitas produksi.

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

Cadangkan skema operasional melalui administrator sebelum deploy. Gunakan akun database khusus dengan izin minimum, file konfigurasi serta cadangan berizin terbatas, loopback untuk penggunaan satu komputer, dan firewall/TLS bila melalui LAN. Kelola rotasi JWT secret dan kata sandi Admin sesuai siklus pemeliharaan. Pengguna harus login ulang setelah deploy versi token ini. Siapkan pengujian restore gagal serta cek integritas sebelum membuka kembali akses. [Panduan keamanan](SECURITY.md)

[Menunggu PRD] Endpoint pembatalan transaksi, pengelolaan akun, daftar cadangan, serta deduplikasi transaksi lintas client dengan perubahan kontrak bisnis.
