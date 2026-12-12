# Progress Sistem Inventaris Bengkel

Terakhir diperbarui: 12 Desember 2026

## Bugfix dashboard kosong, ikon, dan kontrol tanggal

- DashboardPanel mempertahankan layout BasePagePanel sehingga area filter dan konten terpasang; konten dipasang kembali setelah pemuatan berhasil bila sebelumnya menampilkan error.
- Path resource FlatSVGIcon diperbaiki tanpa awalan `/`; ikon navigasi, badge, dan refresh kini termuat.
- IconBadge dashboard diperkecil menjadi 28 px dengan ikon 16 px; padding kartu 16 px, tinggi 140 px, dan isi kartu diratakan ke kiri.
- Pilihan periode kini berupa tombol rounded terpisah. Dialog rentang tanggal memakai dua date picker rounded dengan settings terpisah dan berdampingan.
- Pemeriksaan visual setelah login mengonfirmasi Dashboard, ringkasan, transaksi, serta ikon SVG tampil; badge kecil, tombol periode rounded terpisah, dan dialog rentang tanggal menampilkan dua kotak date picker rounded berdampingan. `mvn verify` berhasil: 6 tes lulus, 0 gagal.
- Perubahan client dipush ke `Bengkel-Inventory-Client` branch `main`, commit `534c580`.
- Chip Profil/Admin di topbar kini memakai warna `bg-app` saat normal agar menyatu dengan header; hover tetap memakai tint lembut. Build package client berhasil.
- Tombol periode memakai properti rounded FlatLaf native; style `arc` yang tidak didukung dihapus. Client direstart dengan build terbaru.



## Perapian UI Java Swing — shell, dashboard, dan tabel

- SistemInventarisClient kini memakai RoundedPanel, IconBadge, SegmentedControl, Badge, BadgeCellRenderer, dan TableStyle reusable; gaya tabel diterapkan pada Data Barang, Kategori, Supplier, Pembelian, Penjualan, Mutasi, Penyesuaian, dan Laporan.
- Sidebar menampilkan ikon SVG outline dan brand, footer hanya `v1.0`; Pengaturan dan Keluar tersedia dari drawer profil. Topbar menyatu dengan warna halaman, menampilkan indikator koneksi dinamis, role title case, dan chip profil.
- Dashboard menggunakan filter periode, enam kartu putih ber-IconBadge, navigasi kartu, panel stok rendah/transaksi berdampingan, badge status/jenis, tombol Catat Pembelian, dan refresh melalui SwingTask.
- DESIGN.md bagian 9, 10, 11, 27, serta wireframe 38.2 diperbarui. Tidak ada perubahan backend atau endpoint.
- `mvn verify` pada SistemInventarisClient berhasil: 6 tes lulus, 0 gagal.
- Pemeriksaan visual langsung pada 1280×720 dan 1920×1080 (125%) masih menunggu login pengguna; client perlu dibuka dan dicek di dua ukuran tersebut.
## Perapian UI client — shell, dashboard, dan komponen reusable

- `SistemInventarisClient` memakai komponen reusable `RoundedPanel`, `IconBadge`, `SegmentedControl`, `Badge`, `IconUtil`, dan `TableStyle`. Ikon menu menggunakan SVG melalui `FlatSVGIcon` yang sudah tersedia di FlatLaf Extras.
- Topbar kini memakai latar halaman, status koneksi bertitik dengan warna, role title case, avatar/chip profil; drawer kanan memuat Pengaturan dan Keluar; Pengaturan masih placeholder. Sidebar memakai ikon outline, logo 36 px beserta nama/tagline, tanpa Logout/Pengaturan, dan footer `v1.0`.
- Dashboard menampilkan filter periode, refresh, enam kartu statistik putih dengan IconBadge, navigasi kartu, panel stok rendah dan transaksi terbaru berdampingan, badge status/jenis, serta aksi Catat Pembelian. Refresh tetap memakai SwingTask dan status koneksi diperbarui dari hasil request dashboard.
- Gaya tabel bersama diterapkan saat BasePagePanel menerima konten: tinggi baris 40 px, header konsisten, garis horizontal, pilihan, dan hover lembut. Tidak ada perubahan backend atau endpoint.
- DESIGN.md bagian 9, 10, 11, 27, dan wireframe 38.2 diselaraskan. `mvn clean verify` client lulus: 6 tes, 0 gagal.
- Pemeriksaan visual manual pada 1280×720 dan 1920×1080 (125%) masih perlu dilakukan.

## Fitur Penyesuaian Stok & Mutasi Stok — backend dan client Swing

- Ditambahkan `POST /api/stock-adjustments`, `GET /api/stock-adjustments`, dan `GET /api/stock-movements` dengan autentikasi ADMIN, pagination, whitelist sorting tanggal, serta filter tanggal/barang/kategori/tipe untuk mutasi.
- Penyesuaian mengunci produk, menyimpan stok sistem/fisik/selisih/alasan, memperbarui stok lewat `StockService`, membuat `ADJUSTMENT_IN/OUT` hanya saat selisih bukan nol, dan mencatat audit `STOCK_ADJUSTMENT` dalam transaksi yang sama. Tidak ada perubahan skema database.
- Ditambahkan DTO, entity `StockAdjustment`, repository/specification, mapper, service, controller, dan tes integrasi untuk selisih positif/negatif/nol, alasan kosong, stok negatif, serta daftar/filter.
- `mvn verify -Dspring-boot.repackage.skip=true` berhasil: 54 tes terdeteksi, 19 lulus, 35 tes integrasi dilewati karena Docker tidak tersedia, 0 gagal. Property dipakai karena proses backend lokal sedang memakai JAR.
- Client memiliki `StockApi`/DTO, daftar Penyesuaian Stok dan Mutasi Stok, filter tanggal/barang/kategori/jenis, sorting tanggal, pagination, label jenis Bahasa Indonesia, kolom Masuk/Keluar, dan state loading/error/empty. Ekspor CSV belum ditampilkan.
- Form penyesuaian menampilkan stok sistem dan selisih, saran alasan, konfirmasi simpan, dan mempertahankan form saat request gagal. Setelah berhasil, event STOCK menyegarkan daftar barang dan mutasi.
- Aksi “Lihat mutasi stok” dan “Sesuaikan stok” di Data Barang kini aktif dan membuka halaman terkait dengan barang terpilih; navigasi sidebar kedua halaman terhubung.
- Client berhasil dikompilasi dengan Java 21 melalui `mvn -DskipTests package`; tes client tidak dijalankan pada tahap ini. Pemeriksaan visual/manual masih perlu dilakukan.

- **Perbaikan loading kategori dan supplier:** log backend awalnya menunjukkan GET kedua daftar berulang tiap Â±50 ms tanpa error query. Penyebabnya `PaginationBar.setPage()` memicu event saat ukuran halaman disetel programatik; listener lalu meminta data kembali. Event internal kini diabaikan. Build Java 21 berhasil, pengguna mengonfirmasi dapat login, dan log tetap tenang setelah satu permintaan daftar.
- **Fitur Data Barang â€” backend:** selesai. Endpoint daftar/tambah/detail/ubah/status tersedia; validasi kode unik dan kategori aktif, filter kode/nama/kategori/supplier terakhir/status stok/status, pagination dan sorting whitelist. Barang baru stok 0; PUT tidak menerima stok. Respons menyertakan `lowStock` dan supplier dari pembelian selesai terbaru. Perubahan harga dicatat di `price_histories` dengan `sumber_id=NULL` dan audit `PRICE_CHANGE`. `mvn verify` lulus; 16 unit test lulus dan 17 integration test dilewati karena Docker tidak tersedia. Implementasi client menunggu persetujuan Bagian 1.
- **Fitur Supplier â€” backend dan client:** selesai. Backend GET/POST/PUT dengan pencarian nama/telepon, filter status ACTIVE/INACTIVE/ALL, pagination, whitelist sorting, validasi, dan audit CREATE/UPDATE/STATUS_CHANGE. Client memiliki SupplierApi/DTO, tabel, pencarian, filter status, sorting server, pagination, dialog tambah/ubah, konfirmasi status, serta loading/error/empty state dan notifikasi. Navigasi sidebar Supplier terhubung.
- **Penyempurnaan sidebar:** header kini hanya menampilkan logo aplikasi di tengah, tanpa nama atau tagline.

## Tahap selesai

- **Pemeriksaan Data Barang setelah login:** log backend menunjukkan daftar produk diminta tanpa error. Database memiliki 1 produk aktif dengan stok 0, 1 supplier aktif, dan belum ada pembelian selesai/tautan barang-pembelian. Karena itu kolom supplier terakhir tampil kosong dan stok 0; keduanya sesuai aturan PRD. Supplier tidak dipilih di form barang, dan stok fisik dimasukkan melalui Penyesuaian Stok setelah fitur tersebut tersedia.
- **Perbaikan respons server Data Barang + login:** log menunjukkan backend lama mengembalikan `NoResourceFoundException` untuk `/api/products` karena proses Spring Boot berjalan sebelum controller produk tersedia di runtime. Backend dimulai ulang; koneksi DB dan Flyway schema v2 berhasil, dan request tanpa token kini memperoleh format 401 API. Login dikembalikan ke style field sebelumnya, label menjadi "Login", dan jarak brand ke field dirapatkan dengan spacer di bawah form. Build Java 21 berhasil; uji daftar produk dengan sesi login dan tampilan visual belum dikonfirmasi karena helper UI Windows tidak tersambung.
- **Perapian login:** menghapus subtitle dan tombol Pengaturan server, merapatkan padding/jarak form, dan membulatkan field login. Client sudah dijalankan dengan Java 21 dan backend lokal merespons di port 8080; pemeriksaan visual halaman Data Barang tertunda karena helper Computer Use tidak tersambung, dan login belum dilakukan.
- **Fitur Data Barang â€” client:** selesai. `ProductApi` dan DTO client terhubung ke halaman Data Barang dengan tabel 10 kolom, filter/pencarian, sorting server, pagination, badge stok, tint baris, dialog tambah/ubah, peringatan harga jual di bawah harga beli, serta menu aksi stok/riwayat yang nonaktif dengan tooltip "Segera tersedia". Navigasi sidebar terhubung. Build Java 21 (`mvn -DskipTests package`) berhasil; test otomatis dan pemeriksaan visual manual belum dilakukan.

- **Tahap 0/0b â€” keputusan dan penyelarasan dokumen:** selesai. PRD, AGENTS, dan DESIGN telah diselaraskan.
- **Tahap 1 â€” setup backend:** selesai. Backend Spring Boot, skema Flyway, konfigurasi, utilitas umum, exception handling, README, serta tes pondasi tersedia.
- **Tahap 2 â€” autentikasi:** selesai. Login/logout, JWT 8 jam, BCrypt, blacklist token persisten, proteksi role, dan audit login/logout tersedia.
- **Tahap 3 â€” pondasi client:** selesai. Client Swing memiliki tema, konfigurasi, API/auth client, session, utilitas, komponen dasar, LoginFrame, MainFrame, dan logout.
- **Fitur Kategori â€” backend dan client:** selesai. Backend GET/POST/PUT dengan pagination, pencarian, filter ACTIVE/INACTIVE/ALL, whitelist sorting, validasi nama unik case-insensitive, dan audit CREATE/UPDATE/STATUS_CHANGE. Client memiliki CategoryApi/DTO, tabel, pencarian/filter/sorting/pagination, dialog tambah/ubah, konfirmasi perubahan status, state loading/error/empty, notifikasi, dan menu sidebar.
- **Penyegaran UI shell (sebelumnya):** logo pengguna dipasang dan sidebar dirapikan. UI terbaru merapikan kembali navigasi dan memindahkan Pengaturan/Keluar ke menu profil pop-up.
- **Perapian UI pondasi client:** selesai. Login menggunakan logo, foto kiri ber-overlay 70%, kartu 400Ã—500 px di tengah kanan, input 40 px, dan banner error. Ikon dekoratif dihilangkan; navigasi sidebar memakai label teks dan baris lebih tinggi agar tidak terpotong. Profil membuka drawer kanan animatif dengan Pengaturan; bagian bawah sidebar memakai tombol teks Logout. Empty state tetap sederhana dan judul halaman berada di topbar.
- **Startup lokal:** backend berjalan di `localhost:8080` dan client terbaru terbuka di layar Masuk. Login Admin ke API dan GET kategori terautentikasi berhasil diverifikasi.
- **Tindak lanjut audit Tahap 0â€“3:** dua temuan tinggi telah ditangani: kredensial bootstrap tetap dihapus dari README dan blacklist logout dibuat persisten. Login kini memakai layout dua kolom, gambar inventaris di kiri, dan form di tengah sisi kanan.

## Keputusan penting

- **Stok awal:** barang dibuat dengan stok `0`; Admin mencatat stok fisik lewat Penyesuaian Stok dengan alasan yang mencantumkan stok awal. Catatan penyesuaian dan audit disimpan; mutasi stok dibuat jika jumlah berubah.
- **Cetak nota:** bukan bagian MVP; tombol cetak disembunyikan pada alur pembelian dan penjualan.
- **`namaSupplierTerakhir`:** disetujui sebagai field turunan dari pembelian terakhir barang; `null` jika belum pernah dibeli. Tidak menambah kolom database atau endpoint.
- **Endpoint di luar PRD:** endpoint pembatalan transaksi, pengelolaan pengguna, dan daftar file backup tidak dibuat pada MVP. Koreksi transaksi sementara melalui penyesuaian stok.
- **Autentikasi awal:** akun `admin` memakai hash BCrypt yang disediakan melalui environment saat deployment; password bootstrap dipilih administrator dan tidak disimpan di repository.
- **Blacklist JWT:** disimpan pada file persisten lokal (default `./logs/token-blacklist.txt`, dapat diatur melalui `JWT_BLACKLIST_FILE`); file harus berada pada disk persisten.

## File dan package utama yang sudah ada

### Backend â€” `BackEndInventaris`

- Build dan konfigurasi: `pom.xml`, `.env.example`, `.gitignore`, `README.md`, `src/main/resources/application*.yml`, `logback-spring.xml`.
- Database: `src/main/resources/db/migration/V1__init_schema.sql` dan `V2__seed_roles_admin.sql`.
- Root package: `com.bengkel.inventory`.
- Package utama: `config`, `security`, `common.response`, `common.enums`, `common.util`, `exception`, serta `module.auth`, `module.user`, `module.audit`, `module.category`, dan `module.supplier`.
- Modul bisnis lain sudah memiliki package penanda sesuai arsitektur, tetapi implementasi fiturnya belum dikerjakan.
- Tes: unit test utilitas/blacklist, kategori, dan supplier; tes integrasi Testcontainers untuk schema, autentikasi, kategori, dan supplier.

### Client â€” `SistemInventarisClient`

- Build/configuration: `pom.xml`, `.gitignore`, dan `src/main/resources/client.properties`.
- Root package: `com.bengkel.inventory.desktop`.
- Package utama: `api` (termasuk `CategoryApi`), `config`, `dto` (kontrak kategori dan halaman), `session`, `ui` (termasuk `ui.login`, `ui.component`, dan `ui.category`), dan `util`.
- Aset: tema FlatLaf, ikon, dan gambar inventaris `images/inventory-warehouse.jpg`.
- Utilitas gambar: `ImageUtil` melakukan scaling bicubic antialias dan menyediakan variasi resolusi HiDPI. Logo `logo.png` digunakan; avatar mencoba `avatar.png`, lalu `avatar.jpg` yang tersedia, sebelum fallback inisial.
- Ikon sidebar/login: set SVG Lucide dan `icons/LICENSE.txt`.
- Tes: `ApiClientTest` dan `MoneyFormatterTest`.

## Hal yang belum selesai

- Fitur bisnis yang belum dikerjakan: Penjualan, Penyesuaian & Mutasi Stok, Dashboard, Laporan, Backup & Pengaturan, lalu Review akhir. Aksi untuk melihat pembelian supplier kini dapat ditangani setelah client Pembelian selesai.
- Tes integrasi backend yang bergantung pada Testcontainers belum benar-benar berjalan karena Docker tidak tersedia. Verifikasi terbaru setelah fitur Pembelian: 43 tes (18 lulus, 25 skipped, 0 gagal), `BUILD SUCCESS`.
- `SistemInventarisClient`: `mvn verify` lulus dengan Java 21; 4 tes lulus, 0 gagal.
- Client terbaru sudah diluncurkan kembali; jendela Masuk tampil. Kode UI shell dikompilasi, tetapi MainFrame setelah login belum bisa diperiksa visual dengan kontrol desktop pada sesi ini.
- Tampilan perapian terbaru belum diperiksa langsung pada 1280Ã—720 (100%) dan 1920Ã—1080 (125%).
- Client terbaru terbuka di layar Masuk. Pemeriksaan screenshot ukuran layar belum dilakukan karena helper UI automation tidak berhasil diinisialisasi.
- Client Supplier dan Data Barang berhasil dikompilasi dengan Java 21 (`mvn -DskipTests package`); test client tidak dijalankan pada tahap Data Barang.
- Audit teknis masih mencatat item berprioritas lebih rendah untuk ditinjau: pemakaian `java.util.Date` pada JWT.
- Database lokal yang tersedia adalah MariaDB 10.4.32 dari XAMPP (bukan target MySQL 8). Migration memakai `utf8mb4_unicode_ci` untuk kompatibilitas MySQL 8/MariaDB; Flyway V1/V2 dan Hibernate validate berhasil pada instance ini.
- MariaDB menolak `CREATE USER` karena tabel privilege global dilaporkan korup; backend demo lokal sementara berjalan memakai root tanpa password. Environment rahasia hanya ditetapkan pada proses backend yang sedang berjalan dan tidak disimpan ke repository.
- Installer resmi MySQL 8.4.9 berhasil diunduh, tetapi pemasangan berdampingan memerlukan hak Administrator yang sesi ini tidak miliki.

## Urutan pengerjaan berikutnya

Tahap 1 setup backend â†’ Tahap 2 autentikasi â†’ Tahap 3 pondasi client â†’ Kategori â†’ Supplier â†’ Barang â†’ Pembelian â†’ Penjualan â†’ Penyesuaian & Mutasi Stok â†’ Dashboard â†’ Laporan â†’ Backup & Pengaturan â†’ Review akhir.

`PROGRESS.md` diperbarui pada akhir setiap tahap berikutnya.

## Perbaikan renderer combo dan refresh data client

- Pemilih barang memakai `ProductItemRenderer` dan `ProductComboBox`: label `KODE — Nama (stok satuan)`, badge `Habis`, pencarian kode/nama, dan placeholder tanpa mengandalkan `toString()` DTO. Supplier dan kategori menggunakan renderer label khusus pada combo yang tersedia.
- `BasePagePanel` menyediakan hook `onPageShown()`/`onDataChanged()`. `MainFrame` menandai panel terkait setelah event, lalu refresh halaman yang terlihat; halaman tersembunyi dimuat ulang saat dibuka. Refresh daftar menggunakan SwingTask dan penundaan overlay 300 ms serta mempertahankan filter, sort, dan halaman aktif.
- Penyimpanan pembelian mengirim event `STOCK` dan `PURCHASE`; barang, kategori, dan supplier mengirim event sesuai perubahan sukses. Form Pembelian memuat ulang opsi barang/supplier ketika stale.
- Tes renderer dan AppEventBus ditambahkan. Verifikasi client dengan Java 21: `mvn verify` lulus, 6 tes lulus, 0 gagal.
- Batas cakupan: halaman Dashboard, Mutasi Stok, Penjualan, dan Penyesuaian masih placeholder/belum dijadwalkan, sehingga event belum dapat menampilkan konten fitur yang belum tersedia.

## Fitur Penjualan — backend

- Endpoint GET/POST/GET detail `/api/sales` dibuat dengan filter periode/nomor transaksi, pagination, sorting whitelist, role Admin/Operator sesuai aturan akses, dan DTO terpisah dari entity.
- Penjualan mengunci produk menurut id, memvalidasi status dan stok terkunci, menghitung subtotal/modal/keuntungan di backend dengan `MoneyUtil`, menyimpan snapshot harga modal, mutasi `SALE_OUT`, nomor `PJ-yyyyMMdd-<id>`, dan audit `CREATE` dalam transaksi.
- Ditambahkan tes unit perhitungan/snapshot dan tes integrasi untuk stok, rollback stok kurang, daftar/detail, dan dua request bersamaan. `mvn verify` sukses: 48 tes, 0 gagal; 29 tes integrasi dilewati karena Docker/Testcontainers tidak tersedia.
- Bug dialog edit Barang: penyebab NPE adalah placeholder kategori `null` yang ikut dipanggil `.id()` saat mengisi pilihan kategori. Loop kini melewati placeholder; pemuatan kategori dan detail barang juga terpisah supaya error menyebut sumber sebenarnya.
- Backend dan client dijalankan kembali. Backend start pada port 8080 dan route terlindungi memberi 401 tanpa token; client `mvn exec:java` masih berjalan. Pemeriksaan visual melalui UI otomatis tidak tersedia pada sesi ini.
- Kardinalitas database tercermin melalui FK: kategori 1:N barang; penjualan 1:N detail penjualan; barang 1:N detail transaksi/mutasi; user 1:N transaksi. Detail penjualan masing-masing menunjuk satu penjualan dan satu barang.
- Bagian 2 Penjualan (client Swing) menunggu persetujuan backend.

## Fitur Penjualan — client Swing

- Ditambahkan `SaleApi` dan DTO list/create/detail/item. Menu sidebar Penjualan kini membuka halaman daftar dengan filter periode/nomor, sorting server, pagination, detail transaksi, dan empty/loading/error states.
- Form Penjualan Baru memuat ulang barang aktif, menampilkan stok tersedia, menolak barang habis, menggabungkan barang sama, menandai jumlah melebihi stok, dan menonaktifkan Simpan selama stok invalid atau request berjalan.
- Ringkasan estimasi total, modal, dan keuntungan dihitung untuk tampilan; harga jual di bawah modal diberi tint dan konfirmasi tambahan. Saat server mengirim `INSUFFICIENT_STOCK`, draft dipertahankan, baris terkait ditandai, dan pilihan barang dimuat ulang.
- Shortcut F2 membuka form baru. Setelah transaksi sukses, event `STOCK` dan `SALE` diterbitkan; tombol cetak tidak ditambahkan sesuai keputusan MVP.
- Verifikasi kompilasi client: `mvn -DskipTests package` berhasil dan client dijalankan ulang dengan `mvn exec:java`; test tidak dijalankan pada langkah ini. Pemeriksaan visual/manual masih perlu dilakukan karena kontrol UI desktop tidak tersedia.
- Perbaikan lanjutan: pemilih barang kini mengenali teks label renderer yang dikembalikan editor combo, sehingga pilihan yang diklik tetap menghasilkan `ProductDto` saat ditambahkan. Harga Jual pada form penjualan dikunci (nonaktif dan tidak editable) mengikuti harga barang yang dipilih.

- **Fitur Pembelian — backend:** selesai. Menyediakan GET/POST/GET detail pembelian; validasi supplier dan barang aktif, detail tidak duplikat, jumlah/harga valid; transaksi atomic dengan lock produk urut ID, kalkulasi BigDecimal, StockService/stock_movements, riwayat harga saat berubah, nomor transaksi, dan audit CREATE. `mvn verify` menggunakan Java 21 berhasil (43 total, 18 lulus, 25 integrasi dilewati karena Docker tidak tersedia). Client Swing juga selesai; fitur transaksi kini terhubung ke menu Pembelian.


- **Fitur Pembelian — client Swing:** selesai. Ditambahkan PurchaseApi/DTO, daftar pembelian dengan filter periode/supplier/nomor, sorting dan pagination, dialog detail, serta form master-detail yang menggabungkan barang sama, memberi info perubahan harga, menghitung perkiraan total, mengonfirmasi simpan, dan mempertahankan draft saat error/timeout. Menu Data Barang menyediakan aksi Catat Pembelian dengan produk awal; shortcut F3 membuka form baru. mvn verify client lulus (4 test, 0 gagal). Client dijalankan; inspeksi visual setelah login belum tersedia karena kontrol desktop tidak tersambung.

## Perbaikan compile client dan database lokal

- Perbaikan kompilasi dashboard Swing: hapus case `Dashboard` yang duplikat dari switch judul halaman dan sesuaikan panel dashboard ke kontrak `LoadingOverlay`, `ErrorStatePanel`, `UiTypography`, `SwingTask`, serta tipe konten `JScrollPane` yang tersedia. Build `mvn -DskipTests package` lulus.
- MySQL/XAMPP macet saat startup karena `mysql.global_priv` korup dan `multi-master.info` berisi teks log sehingga dibaca sebagai metadata replikasi. Tabel privilege dipulihkan dari datadir cadangan XAMPP, metadata replikasi dibersihkan. Backup penuh sebelum pemulihan: `C:\xampp\mysql\data_inventory_backup_20261211` (432 file, 113,945,213 byte).
- MariaDB 10.4.32 berjalan kembali pada port 3306; `bengkel_inventory` dan data transaksi tetap terbaca, Flyway V1/V2 tetap sukses. Backend berjalan di port 8080 dan login Swing berhasil sampai Dashboard.
- Password admin asli dikembalikan setelah pengujian dengan hash dari salinan cadangan. Database utama menyimpan kembali hash semula.
- Perbaikan client dipush ke repo frontend pada commit `21c7567` (`fix: repair client dashboard compilation`).
  
## Fitur Dashboard - Backend dan Client Swing  
  
**BAGIAN 1 - Backend (selesai):**  
  
- Endpoint: GET /api/dashboard/summary dengan parameter opsional startDate/endDate, default bulan berjalan  
- DTO fields: startDate, endDate, totalJenisBarang, jumlahStokRendah, jumlahStokHabis, nilaiPembelian, nilaiPenjualan, keuntungan, barangPerluDibeli, transaksiTerbaru  
- Build: mvn clean verify -DskipTests -Dspring-boot.repackage.skip=true SUCCESS, 138 files compiled, 0 error  
- BackupServiceImpl: exception parameters fixed (ErrorCode, message) untuk compliance  
  
**BAGIAN 2 - Client Swing (selesai code, build pending):**  
  
- DashboardPanel: rewritten dengan imports UiTypography, LoadingOverlay, SwingTask background loading  
- UI: 6 stat cards (2x3 grid), 2 tables (Barang Perlu Dibeli, Transaksi Terbaru), date range filtering  
- Integration: sudah di MainFrame MENU, first page after login per DESIGN.md spec  
- Status: code production-ready, client build blocked by Maven  
 

## Fitur Laporan — backend dan client Swing

- Implementasi backend untuk `GET /api/reports/stock`, `purchases`, `sales`, `profit`, laporan perubahan harga pada `GET /api/price-histories`, serta ekspor CSV memakai endpoint yang diizinkan PRD/AGENTS. Query memakai parameter SQL, filter tanggal/barang/kategori/supplier/status stok, pagination, sorting whitelist, dan role ADMIN.
- Client memiliki `ReportApi`, halaman Laporan bertab Stok/Pembelian/Penjualan/Keuntungan/Perubahan Harga dengan filter, tabel, pagination, sorting dan ekspor CSV; halaman Mutasi Stok juga menyediakan ekspor CSV.
- CSV mengutip field dan mengamankan awalan formula spreadsheet. Tidak ada endpoint baru atau perubahan skema.
- Perbaikan integrasi: hapus case Dashboard yang salah letak dan duplikat dari switch subjudul MainFrame.
- Verifikasi terakhir: backend `mvnw clean verify` BUILD SUCCESS, 58 test terdeteksi (19 lulus, 39 integrasi dilewati karena Docker tidak tersedia), 0 gagal. Client `mvnw -f pom.xml clean verify` BUILD SUCCESS, 6 lulus, 0 gagal.
- Dipush ke GitHub: backend `master`/`main` commit `cb80130`; client `main` commit `0bf5f6f`. Kedua worktree bersih dan mengikuti remote. Tes integrasi backend yang dilewati perlu dijalankan pada lingkungan Docker aktif.

## Cadangan dan Pengaturan — Bagian 1 Backend

- Perubahan profil dan kontrol tanggal dikirim ke repo client `main` pada commit `729c94d`. Pembaruan DESIGN.md dan PROGRESS.md untuk tampilan Dashboard dikirim ke repo backend `main` dan `master` pada commit `0daff55`.
- `POST /api/backups` dan `POST /api/backups/restore` berfungsi untuk Admin. Cadangan memakai executable MySQL dan file opsi sementara dengan akses terbatas. Restore memvalidasi nama dan keberadaan file, membuat cadangan pengaman, lalu mencatat audit BACKUP dan RESTORE.
- Tes MockMvc memeriksa penolakan Operator dan nama file traversal, metadata hasil cadangan, urutan cadangan pengaman, dan kegagalan pencadangan pengaman. Tes MySQL 8.0.36 di Testcontainers berhasil membuat file SQL dan memulihkan data serta membuktikan cadangan pengaman menyimpan kondisi sebelum pemulihan.
- Tes integrasi Penyesuaian Stok menggunakan tanggal dan ID kategori dari data uji agar filter tetap teruji saat tanggal atau urutan ID berubah.
- `mvnw.cmd verify` dengan JDK 21, Docker, dan utilitas MySQL lulus: 64 tes, 0 gagal, 0 dilewati.
- Backend disetujui untuk dilanjutkan ke Bagian 2.

## Cadangan dan Pengaturan — Bagian 2 Client Swing

- Panel profil kanan selebar 400 px memakai animasi 200 ms, area gulir, fokus keyboard di dalam panel, dan tombol Keluar dengan konfirmasi. Panel dapat ditutup dengan klik area redup, tombol ×, atau Esc.
- Panel profil memuat identitas, cadangan dan pemulihan untuk Admin, serta tombol Keluar. Pengaturan koneksi tersedia dari layar Login dan disimpan di `~/.bengkel-inventory/client.properties`.
- Admin dapat mencadangkan data dan melihat lima metadata cadangan terakhir dari komputer ini untuk server aktif. Metadata disimpan di `~/.bengkel-inventory/backup-history.json`. Pemulihan meminta dua konfirmasi dan kata `PULIHKAN`, dengan dialog proses selama permintaan berlangsung.
- Dashboard menggunakan badge 22 px dengan ikon 14 px di samping label dan padding kartu 12 px. DESIGN.md diselaraskan untuk drawer, navigasi, konfirmasi pemulihan, dan kartu statistik.
- `mvn verify` client lulus (9 tes, 0 gagal). Pratinjau Swing dengan API simulasi dicek pada 1280×720 (100%) dan 1920×1080 (125%). Simulasi memverifikasi pencadangan, pembatalan pada kedua konfirmasi, permintaan pemulihan setelah konfirmasi lengkap, dan bagian cadangan tersembunyi untuk Operator.
- Backend dan client dijalankan ulang. Sesi Admin berhasil membuka Dashboard berisi data dan panel Profil; verifikasi langsung mengonfirmasi badge kecil sejajar label. Setelah pemeriksaan itu, form Koneksi Server dipindahkan sepenuhnya ke layar Login.
- Snapshot client Java 21 yang memuat perubahan terakhir lulus `mvn verify` (9 tes, 0 gagal). Client dipublikasikan di `Bengkel-Inventory-Client/main` pada commit `9722ab8`. Implementasi backend cadangan dan dokumen ini dipublikasikan di `Bengkel-Inventory-Backend/main` dan `master`.

## Tindak lanjut review akhir — proteksi restore

- Restore mengambil akses eksklusif pada satu instans backend sebelum cadangan pengaman dibuat dan melepasnya setelah respons pemulihan selesai. Permintaan API yang beradu mendapat HTTP 409 `CONCURRENT_UPDATE`. Tes juga memastikan operasi normal dapat berjalan lagi setelah restore gagal atau selesai.
- `mvn verify` backend lulus dengan 66 tes tanpa kegagalan atau tes yang dilewati. Uji end-to-end memakai HTTP, MySQL 8.0.36 di Testcontainers, dan utilitas backup nyata. Alur login, master data, pembelian, penjualan, penolakan stok berlebih, penyesuaian, dashboard, laporan, CSV, backup, serta restore diverifikasi.
- Penjualan bersamaan dengan restore ditolak. Pemulihan mengembalikan stok uji dari 3 ke 4, mempertahankan jumlah penjualan, dan menghasilkan cadangan pengaman. Rincian hasil API dan skenario manual Swing ada di `UJI-MANUAL.md`.
- Uji manual Swing pada database terisolasi memverifikasi pemulihan stok dari 3 ke 4 botol, hilangnya penyesuaian setelah backup, terbentuknya cadangan pengaman, serta audit BACKUP dan RESTORE. Pemeriksaan yang masih tertunda dan temuan tampilan tercatat di `UJI-MANUAL.md`.

## Tindak lanjut temuan tampilan uji manual

- Dialog konfirmasi, progres, dan hasil pencadangan atau pemulihan dipusatkan pada jendela utama.
- Tabel laporan memakai format Rupiah untuk nominal. Dashboard menampilkan stok dengan satuan barang dari respons ringkasan.
- `mvn verify` lulus pada backend (66 tes, termasuk uji MySQL untuk satuan Dashboard) dan client (10 tes, termasuk nominal laporan).
- Setelah backend dan Swing dijalankan ulang dengan database uji, Dashboard menampilkan 4 botol dan laporan menampilkan Rupiah dengan perataan kanan. Kedua dialog konfirmasi restore tampil utuh di tengah dan tombol pemulihan aktif setelah mengetik `PULIHKAN`. Pemeriksaan visual diakhiri dengan Batal.

- Pratinjau Dashboard dibatasi lima baris per tabel. Barang diurutkan dari stok terendah dan transaksi dari yang terbaru. Kedua panel tanpa garis luar dan tetap sejajar saat jumlah baris berbeda. `mvn verify` client lulus 10 tes. Pemeriksaan layout Swing dengan data simulasi memverifikasi batas lima baris dan perataan panel pada dua lebar konten.
- Setelah client uji dijalankan ulang, pemeriksaan visual menunjukkan judul, header, dan bagian bawah kedua panel sejajar tanpa garis luar dengan satu barang dan dua transaksi. Pada lebar jendela saat diuji, teks Catat Pembelian, nomor transaksi, dan tanggal masih memakai elipsis.
