# Audit Kesesuaian Tahap 0–3

Tanggal audit: 10 Desember 2026  
Cakupan: keputusan PRD, setup backend, autentikasi, dan pondasi desktop client. Audit awal bersifat read-only; tindak lanjut setelahnya memperbaiki dua temuan tinggi dan tata letak login.

## Ringkasan

| Status | Jumlah |
|---|---:|
| SESUAI | 18 |
| TIDAK SESUAI | 2 |
| PERLU DICEK | 3 |
| BELUM DIJADWALKAN | 1 |

Total 23 butir audit A–G. Satu baris cakupan bertanda BELUM DIJADWALKAN dikecualikan dari hitungan.

## Hasil audit

| No | Item | Status | Bukti (file:baris) | Acuan dokumen (bagian) | Usulan perbaikan |
|---:|---|---|---|---|---|
| 1 | Keputusan Prompt 0b tercatat dan konsisten di PRD, AGENTS, DESIGN | SESUAI | `PRD.md:474-478`; `AGENTS.md:295,439,654,998`; `DESIGN.md:287,303,374,447,453` | PRD §30; AGENTS §6.1, §9, §15, §26; DESIGN §12, §16, §20 | Tidak ada. Keputusan cetak nota, `namaSupplierTerakhir`, endpoint yang tidak ditambah, dan input stok awal selaras. |
| 2 | Semua tabel dan kolom sesuai PRD, tanpa tabel/kolom tambahan | SESUAI | `BackEndInventaris/src/main/resources/db/migration/V1__init_schema.sql:1-191` (13 tabel) | PRD §19; AGENTS §5.5, §26 | Tidak ada; pemeriksaan berdasarkan definisi migration. Eksekusi MySQL aktual masih menunggu Docker (lihat no. 22). |
| 3 | DECIMAL(15,2), stok INT/CHECK, unique, FK, index, InnoDB, utf8mb4 | SESUAI | `V1__init_schema.sql:20-59,61-76,78-125,127-190` | AGENTS §5.5, §26 | Tidak ada. Unique kategori memakai collation case-insensitive MySQL 8. |
| 4 | Seluruh ID BIGINT AUTO_INCREMENT; seed admin memakai hash BCrypt | SESUAI | `V1__init_schema.sql:1-190`; `V2__seed_roles_admin.sql:1-6`; `application.yml:17-20`; `FlywaySchemaIntegrationTest.java:40-56,68-80` | AGENTS §22-23, §26 | Hash disuplai melalui placeholder environment. README kini meminta password bootstrap saat deployment dan tidak memuat nilai tetap. |
| 5 | Package/layer backend sesuai struktur AGENTS | PERLU DICEK | `BackEndInventaris/src/main/java/com/bengkel/inventory/` (auth, user, audit, security, common, exception, config); tidak ada `config/JacksonConfig.java` | AGENTS §3, §5-13 | Pertimbangkan apakah konfigurasi Jackson implisit Spring Boot memang memenuhi struktur yang diminta; modul domain selain auth memang belum dijadwalkan. |
| 6 | Bentuk ApiResponse, PageResponse, ErrorResponse | SESUAI | `common/response/ApiResponse.java:5-13`; `PageResponse.java:5`; `ErrorResponse.java:6`; `GlobalExceptionHandler.java:85-89` | AGENTS §12; PRD §23 | Tidak ada pada bentuk response. HTTP errors dari security juga menggunakan `ErrorResponse`. |
| 7 | ErrorCode dan HTTP mapping, termasuk INSUFFICIENT_STOCK=400 | SESUAI | `exception/ErrorCode.java:6-16`; `GlobalExceptionHandler.java:58-60` | AGENTS §11, §13 | Tidak ada. |
| 8 | Konfigurasi validasi JPA, zona waktu, dan rahasia environment | SESUAI | `application.yml:4-30`; `application-dev.yml:1-10`; `application-prod.yml:1-7` | AGENTS §23 | Nilai rahasia tidak di-hardcode; untuk menjalankan aplikasi tetap harus mengisi environment. |
| 9 | Logging backend sesuai; tidak merekam password/token | SESUAI | `logback-spring.xml:1-29`; `AuthServiceImpl.java:49-76`; `AuditLogServiceImpl.java:29-53`; `RequestIdFilter.java` | AGENTS §21, §24 | Tidak ditemukan pencatatan password/token pada jalur aplikasi yang diaudit. Logging client belum memakai konfigurasi file `logs/desktop.log` (AGENTS §24); bukan blocker autentikasi. |
| 10 | Endpoint production hanya login/logout, tidak ada endpoint tambahan | SESUAI | `module/auth/controller/AuthController.java:18,27,32`; pencarian seluruh `*Mapping` pada `src/main/java` hanya menemukan dua pemetaan auth | PRD §21; AGENTS §6.1 | Tidak ada. Endpoint contoh pengujian hanya dideklarasikan di test configuration. |
| 11 | BCrypt, JWT secret environment, expiry 8 jam, blacklist logout | SESUAI | `SecurityConfig.java:34-37`; `JwtTokenProvider.java:22-49`; `application.yml:25-31`; `TokenBlacklist.java:20-132`; `TokenBlacklistTest.java:15-29` | PRD §9.1, §20-21; AGENTS §22 | Blacklist kini disimpan atomik pada file runtime lokal dan dibaca kembali saat backend mulai. File harus memakai disk persisten dan akses dibatasi ke akun service. |
| 12 | Semua route selain login terlindungi; 401/403 dalam ErrorResponse | SESUAI | `SecurityConfig.java:52-88`; `AuthController.java:32-35`; `JwtAuthenticationFilter.java:32-60` | AGENTS §11-13, §22; PRD §24 | Pengujian integrasi sudah ditulis, tetapi runtime-nya belum terlaksana karena Docker tidak tersedia (no. 22). |
| 13 | Audit LOGIN_SUCCESS, LOGIN_FAILED REQUIRES_NEW, LOGOUT | SESUAI | `AuthServiceImpl.java:49-76`; `AuditLogServiceImpl.java:29-53`; `AuditAction.java:3-7` | AGENTS §21-22 | Tidak ada pada implementasi yang diperiksa. Pengujian audit termasuk tes Testcontainers yang di-skip. |
| 14 | Tidak ada fitur autentikasi di luar PRD, misalnya account lockout | SESUAI | `AuthServiceImpl.java`; pencarian `lockout`, `failedAttempts`, dan counter percobaan login tidak menemukan implementasi | PRD §9.1, §24; AGENTS §22 | Tidak ada. |
| 15 | Client tanpa JDBC/JPA/MySQL; panel tidak membuat request sendiri | SESUAI | `SistemInventarisClient/pom.xml:31-59`; `ui/MainFrame.java`, `ui/login/LoginFrame.java`; request dipanggil melalui `AuthApi`/`ApiClient` | AGENTS §4, §27-29 | Tidak ada. POM client tidak memuat dependency database. |
| 16 | Request UI melalui SwingWorker/SwingTask, bukan EDT | SESUAI | `util/SwingTask.java:8-40`; `LoginFrame.java:153-167`; `MainFrame.java:230-243` | AGENTS §29, §31 | Pada tahap ini seluruh pemanggilan login/logout dari UI dibungkus SwingTask. Fitur berikutnya harus mempertahankan pola ini. |
| 17 | ApiClient menangani timeout/koneksi/401 dan tidak retry POST otomatis | SESUAI | `api/ApiClient.java:53-66,76-117`; `BengkelDesktopApp.java:34-56` | AGENTS §27, §29 | Tidak ditemukan mekanisme retry otomatis. Penanganan 401 menghapus session dan menjadwalkan kembali ke LoginFrame. |
| 18 | Token hanya disimpan di memori | SESUAI | `session/UserSession.java:3-36`; `ClientConfig.java:43-63` | AGENTS §22, §27 | File konfigurasi hanya memuat URL dan timeout; tidak ditemukan penulisan token. |
| 19 | Warna, tipografi, spacing, dan shell Login/Main sesuai DESIGN | TIDAK SESUAI | `config/UiColors.java:5-30`; `UiTypography.java:5-22`; `UiSpacing.java:3-18`; `ui/MainFrame.java:121-123,164-205`; `ui/component/MoneyField.java:17-19` | DESIGN §4-10, §37.2, §38.1; AGENTS §28 | Warna judul grup sidebar `#9FB3C8` dan beberapa jarak `8/10` ditulis langsung di komponen, padahal aturan memusatkan warna/spacing pada token. Selain itu layout belum diverifikasi visual pada 1280×720/125%. |
| 20 | Label memakai istilah DESIGN §37.1 | SESUAI | `LoginFrame.java:38,72,114`; `MainFrame.java:195-196,226-227`; `MessageDialog.java:25-39` | DESIGN §37.1, §38.1 | Istilah utama yang tampil adalah Masuk, Keluar, Simpan, Batal, dan Pengaturan. |
| 21 | Larangan teknis AGENTS §31 pada dua proyek | TIDAK SESUAI | `BackEndInventaris/src/main/java/com/bengkel/inventory/security/JwtTokenProvider.java:11,37-43` | AGENTS §31 (java.util.Date dilarang pada kode aplikasi) | Pustaka JWT saat ini menerima waktu melalui `Date`; sesuaikan penggunaan agar mematuhi larangan teknis tanpa mengubah kontrak token. Pemeriksaan lain tidak menemukan `double/float` uang, SQL concatenation, `System.out.println`, `printStackTrace`, catch kosong, `@Data`, atau `ddl-auto update/create`. |
| 22 | `mvn verify` pada kedua proyek | PERLU DICEK | Hasil terminal terbaru: backend 11 tes (5 lulus, 6 skipped), client 4 tes lulus; 0 gagal; BUILD SUCCESS keduanya | AGENTS §25, §32 | Jalankan ulang backend dengan Docker aktif agar keenam tes MySQL/Testcontainers benar-benar dieksekusi; sampai itu, schema dan autentikasi belum memiliki bukti runtime. |
| 23 | Test wajib Tahap 1–3 yang relevan dan belum ada/terverifikasi | PERLU DICEK | `FlywaySchemaIntegrationTest.java:67-150` berisi tes schema, login sukses/gagal/kosong, 401, logout-blacklist, dan 403; keenamnya skipped tanpa Docker. Client: `ApiClientTest.java`, `MoneyFormatterTest.java` berjalan | AGENTS §25; cakupan tes Tahap 1-3 | Tes wajib backend tersedia dalam source, jadi belum ada kasus wajib yang hilang untuk autentikasi; tetapi semuanya perlu dijalankan dengan Docker. Belum ada tes terpisah yang membuktikan audit `LOGIN_FAILED` tetap commit ketika transaksi login rollback selain tes integrasi yang di-skip. Tes transaksi bisnis belum dijadwalkan. |
| — | Fitur bisnis di luar Tahap 0–3 (kategori, barang, transaksi, stok, laporan, backup) | BELUM DIJADWALKAN | `AuthController.java:27-35`; placeholder UI `MainFrame.java:210-213` | Tahapan kerja; PRD §21; DESIGN §39 | Tidak dihitung sebagai kesalahan Tahap 0–3. Implementasikan hanya pada tahapan yang sudah ditetapkan. |

## Temuan tingkat tinggi sebelum Prompt 4 (ditangani)

1. **Kredensial bootstrap admin dalam README — diperbaiki.** Password tetap sudah dihapus; operator memasukkan password unik saat deployment dan menyimpan hash saja di environment.
2. **Logout setelah backend restart — diperbaiki.** `TokenBlacklist` memakai file persisten `./logs/token-blacklist.txt` secara default (dapat diatur melalui `JWT_BLACKLIST_FILE`). Tes unit membuat instance blacklist baru untuk memverifikasi JTI tetap ditolak.

Temuan no. 21 (java.util.Date) dan no. 19 (nilai warna/spacing di luar token) adalah ketidaksesuaian teknis/desain, tetapi risikonya lebih rendah daripada dua temuan di atas.

## Hasil `mvn verify`

| Proyek | Hasil | Tes | Catatan |
|---|---|---:|---|
| `BackEndInventaris` | BUILD SUCCESS | 11 total; 5 berjalan lulus, 6 skipped; 0 gagal | Termasuk tes persistensi blacklist baru. Testcontainers tidak menemukan Docker environment; enam tes integrasi schema dan autentikasi tidak dijalankan. |
| `SistemInventarisClient` | BUILD SUCCESS | 4 berjalan lulus; 0 gagal/skipped | ApiClient success/error parsing dan MoneyFormatter. |

## Menjalankan aplikasi setelah audit

Backend dicoba melalui `mvn spring-boot:run`, tetapi startup gagal karena `JWT_SECRET` tidak tersedia (`IllegalStateException` dari `JwtTokenProvider`). Environment `DB_URL`, `DB_USERNAME`, `JWT_SECRET`, dan `ADMIN_PASSWORD_HASH` tidak tersedia, MySQL tidak menerima koneksi pada `localhost:3306`, dan Docker environment tidak tersedia. Jadi backend belum bisa dijalankan sampai environment dan database disiapkan.

Client berhasil dijalankan menggunakan Java 21 dan Maven `exec:java`; halaman login memakai tata letak dua kolom dengan foto gudang di sisi kiri. Login belum dapat diverifikasi karena backend belum aktif. Audit tidak mengisi kredensial yang tidak tersedia.
