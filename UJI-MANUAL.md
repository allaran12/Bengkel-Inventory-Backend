# Uji manual end-to-end — Sistem Inventaris Bengkel

Uji manual Swing 12 Desember 2026 tercatat pada kolom hasil aktual. Pemulihan final melalui Swing lulus setelah konfirmasi pengguna.

## Hasil uji API pada database terisolasi

`BackupMySqlIntegrationTest.inventoryFlow_preservesDataAcrossBackupAndRejectsSalesDuringRestore` menjalankan alur utama lewat server HTTP dan MySQL 8.0.36 di Testcontainers. Uji ini melengkapi skenario manual Swing berikut.

| Pemeriksaan | Hasil API |
|---|---|
| Login salah dan benar, kategori duplikat, tambah supplier dan barang | Lulus. Barang baru berstok 0. |
| Pembelian, detail penjualan, dan penolakan stok berlebih | Lulus. Stok 0 → 10 → 6. Penjualan 7 saat stok 6 ditolak, tanpa transaksi atau mutasi tambahan. |
| Penyesuaian dan mutasi | Lulus. Stok 6 → 4 dan mutasi pembelian, penjualan, serta penyesuaian terdeteksi. |
| Dashboard, laporan, dan ekspor | Lulus. Pembelian Rp 120.000, penjualan Rp 72.000, modal Rp 48.000, dan keuntungan Rp 24.000. Laporan periode lain kosong dan CSV sesuai data uji. |
| Pencadangan dan pemulihan | Lulus. Cadangan menyimpan stok 4, cadangan pengaman mencakup penyesuaian 4 → 3, dan pemulihan mengembalikan stok ke 4. |
| U14 saat pemulihan nyata | Lulus. Penjualan bersamaan ditolak dengan 409 `CONCURRENT_UPDATE`, jumlah penjualan tidak berubah, dan operasi tulis berhasil lagi setelah restore. |

Kolom hasil aktual di bawah mencatat pengujian melalui client Swing.

Sesi manual menggunakan backend `http://127.0.0.1:18081`, container MySQL 8 `inventory-manual-qa`, dan database `bengkel_inventory_manual_qa`. Saat mulai, tabel barang kosong dan akun uji Admin serta Operator tersedia.

## Persiapan

1. Siapkan database MySQL **uji yang terpisah** dan akun Admin uji. Jalankan backend dari NetBeans 22 dengan JDK 21, `DB_URL` yang menunjuk ke database uji, `BACKUP_DIR` terpisah, dan path `mysqldump` serta `mysql` yang benar. Pastikan Flyway berhasil dan Hibernate memakai `ddl-auto: validate`.
2. Jalankan `BengkelDesktopApp` dari proyek Maven client. Di layar Login, buka **Pengaturan server** dan arahkan ke backend uji. Gunakan database uji yang bersih agar angka Dashboard berikut dapat dibandingkan langsung.
3. Gunakan satu hari transaksi dalam zona Asia/Jakarta untuk semua langkah. Catat kode barang, ID barang, nomor pembelian dan penjualan, serta nama file backup. Gunakan nama unik jika skenario diulang.
4. Untuk uji restore, gunakan folder backup dan database uji saja. Hentikan transaksi dari client lain selama pemulihan.

| Data | Nilai |
|---|---|
| Kategori | Oli Uji |
| Supplier | Supplier Oli Uji |
| Barang | `UJI-OLI-001`, Oli Mesin Uji, satuan botol |
| Harga saat membuat barang | Beli Rp 10.000, jual Rp 18.000 |
| Stok minimum | 5 botol |

## Skenario utama

| ID | Langkah | Hasil yang diharapkan | Hasil aktual |
|---|---|---|---|
| U01 | Login dengan field kosong, lalu dengan kata sandi salah. Terakhir, login sebagai Admin dengan kredensial yang benar. | Field kosong tidak dikirim. Login salah menampilkan pesan umum. Login valid membuka Dashboard dan profil berlabel Admin. | Sebagian. Login Admin dilakukan pengguna dan Dashboard menunjukkan Terhubung. Field kosong dan sandi salah belum diulang di Swing. |
| U02 | Tambah kategori **Oli Uji** dan supplier **Supplier Oli Uji**. Cari keduanya, lalu coba buat kategori dengan nama sama dan kapitalisasi berbeda. | Kedua data dapat ditemukan. Duplikat kategori ditolak dan data sebelumnya tetap ada. | Sebagian. Kategori dan supplier berhasil ditambah dan terlihat di daftar. Pencarian dan duplikat beda kapitalisasi belum diuji di Swing. |
| U03 | Tambah **Oli Mesin Uji** dengan data di atas. Cari barang berdasarkan kodenya. | Stok awal 0, status Habis, stok minimum 5. Supplier terakhir masih kosong. | Sebagian. Barang baru tampil 0 botol, Habis, minimum 5, dan supplier kosong. Pencarian berdasarkan kode belum diuji. |
| U04 | Buat pembelian dengan supplier uji, tambah 10 botol dengan harga beli Rp 12.000, lalu konfirmasi. Buka detail pembelian, Data Barang, dan Mutasi Stok. | Nomor transaksi berawalan `PB-`, total Rp 120.000, stok 0 → 10. Mutasi **Pembelian +10** dan perubahan harga beli Rp 10.000 → Rp 12.000 tercatat. Supplier terakhir terisi. | Lulus untuk pencatatan. `PB-20261212-000001` Rp 120.000, mutasi masuk 10 (0 menjadi 10), harga beli Rp 10.000 menjadi Rp 12.000, dan supplier terakhir terisi. Dialog detail belum dibuka. |
| U05 | Buat penjualan 4 botol dengan harga jual Rp 18.000. Buka detail dan cek Mutasi Stok. | Nomor transaksi berawalan `PJ-`, total Rp 72.000, modal Rp 48.000, keuntungan Rp 24.000, stok 10 → 6. Mutasi **Penjualan −4** dapat ditelusuri ke nomor transaksi. | Lulus untuk pencatatan. `PJ-20261212-000001` Rp 72.000, modal Rp 48.000, keuntungan Rp 24.000, dan mutasi keluar 4 (10 menjadi 6). Kolom referensi mutasi menampilkan Penjualan #1. Dialog detail belum dibuka. |
| U06 | Coba buat penjualan baru 7 botol saat tersedia 6. Jika UI mencegah pengiriman, jalankan juga pemeriksaan API di bawah. | UI menunjukkan stok yang tersedia dan memblokir simpan. API mengembalikan HTTP 400 dengan kode `INSUFFICIENT_STOCK`. Stok tetap 6; tidak muncul transaksi atau mutasi penjualan baru. | Lulus. Jumlah 7 ditolak saat tersedia 6, pesan stok tampil dan tombol simpan nonaktif. Riwayat hanya memuat satu mutasi penjualan. HTTP 400 dan rollback diverifikasi dalam uji API. |
| U07 | Buka **Penyesuaian Stok**, masukkan stok fisik 4 dan alasan *Stok opname uji*. Batal sekali pada konfirmasi, lalu ulangi dan simpan. | Batal tidak mengubah stok. Setelah disimpan, stok 6 → 4, selisih −2, mutasi **Penyesuaian −2** dan alasan tercatat. Barang berstatus Stok Rendah karena 4 ≤ 5. | Lulus. Pembatalan konfirmasi mempertahankan form. Simpan mencatat satu penyesuaian 6 menjadi 4, selisih −2, alasan Stok opname rutin dan mutasi keluar 2. |
| U08 | Buka **Dashboard** dengan periode yang mencakup hari transaksi. Periksa daftar stok rendah dan transaksi terakhir. | Barang uji terlihat sebagai stok rendah, pembelian Rp 120.000, penjualan Rp 72.000, keuntungan Rp 24.000. Pembelian dan penjualan muncul pada transaksi terakhir. Periode yang mengecualikan hari transaksi tidak menghitung dua transaksi tersebut. | Sebagian. Bulan ini menampilkan stok rendah 4 botol, Rp 120.000 pembelian, Rp 72.000 penjualan, Rp 24.000 keuntungan, dan dua transaksi terbaru. Periode kosong belum diperiksa di Swing. |
| U09 | Buka tab Pembelian, Penjualan, Keuntungan, Stok, dan Perubahan Harga. Filter dengan tanggal transaksi dan barang jika tersedia. Cek lagi memakai periode tanpa transaksi. | Nomor dan hasil sesuai langkah sebelumnya. Keuntungan tetap memakai harga modal saat transaksi. Laporan periode kosong tidak menyertakan transaksi uji. Laporan Stok menampilkan stok saat ini. | Sebagian. Tab Stok, Keuntungan dan Perubahan Harga menunjukkan data yang cocok. Format uang memakai notasi ilmiah dan status stok tampil sebagai kode LOW. Tab Pembelian/Penjualan dan filter belum diperiksa di Swing. |
| U10 | Ekspor CSV dari laporan Penjualan dan Keuntungan dengan filter aktif, serta dari Mutasi Stok. Buka file hasil. | Header terbaca. Baris dan angka sesuai filter serta transaksi uji. CSV mutasi memuat perubahan 0 → 10 → 6 → 4. | Sebagian. CSV Keuntungan tersimpan sebagai `keuntungan-swing-1613.csv`. Isinya satu baris transaksi dengan total 72000.00, modal 48000.00, keuntungan 24000.00. Ekspor Penjualan dan Mutasi belum diuji di Swing. |
| U11 | Klik profil Admin lalu pilih **Cadangkan Sekarang**. Catat nama file yang dihasilkan. | Dialog proses tampil sementara. Nama file, ukuran positif, dan waktu muncul; file `.sql` ada di direktori backup server dan metadata masuk riwayat lokal. | Lulus. Dialog proses, hasil dan riwayat lokal tampil. `bengkel_inventory_20261212_161709.sql` ditemukan di direktori backup uji dengan ukuran 21.398 byte. |
| U12 | Buat penyesuaian uji 4 → 3 setelah backup. Pilih file cadangan U11 dan coba batal di masing-masing dari dua langkah konfirmasi. Ulangi dengan kata yang salah, lalu dengan `PULIHKAN` yang persis. | Saat batal atau kata salah, stok tetap 3. Setelah pemulihan, stok kembali 4 dan penyesuaian 4 → 3 tidak ada di database yang dipulihkan. Cadangan pengaman hasil restore ada di server; audit `BACKUP` dan `RESTORE` tercatat. | Lulus. Kedua tombol Batal berfungsi dan input PULIH membuat tombol pemulihan tetap nonaktif. Setelah konfirmasi pengguna, Swing menampilkan pesan berhasil dan stok kembali dari 3 ke 4 botol. Riwayat hanya memuat penyesuaian 6 menjadi 4. Cadangan pengaman `bengkel_inventory_20261212_163148.sql` berukuran 21.710 byte. MySQL mencatat satu audit BACKUP dan satu RESTORE. |
| U13 | Keluar, lalu login sebagai Operator uji jika akun tersedia melalui setup. Buka panel profil. | Operator dapat keluar dari profil dan bagian cadangan tidak tampil. Percobaan melalui API backup/restore dengan token Operator mendapat 403. | Belum diuji di Swing. Sesi manual menggunakan Admin. |
| U14 | Di database uji, mulai restore dari client pertama. Saat restore masih aktif, coba kirim penjualan yang valid dari client kedua. Setelah restore selesai, coba lagi. | Saat restore aktif, API menolak dengan HTTP 409 `CONCURRENT_UPDATE`. Stok dan riwayat penjualan tidak berubah akibat permintaan yang ditolak. Operasi tulis kembali tersedia setelah restore selesai. | Belum diulang di Swing dengan dua client. Lulus pada uji integrasi HTTP/MySQL. |

### Pembuktian API untuk U06

Gunakan API client dengan token Admin untuk environment uji. Kirim `POST /api/sales` dengan JSON di bawah. Ganti ID dan tanggal dengan nilai uji sendiri. Pada saat permintaan ini dikirim, stok barang harus tepat 6. Jangan menyimpan token atau kata sandi dalam catatan hasil uji.

```json
{
  "tanggal": "2026-12-12T10:00:00",
  "items": [
    { "productId": 1, "jumlah": 7, "hargaJual": 18000.00 }
  ]
}
```

Catat HTTP 400, kode `INSUFFICIENT_STOCK`, stok sebelum dan sesudah, serta jumlah penjualan dan mutasi untuk barang uji sebelum dan sesudah. Jika ingin menguji penolakan pada UI ketika stok berubah setelah form dibuka, gunakan dua client uji dan catat juga transaksi sah dari client kedua agar tidak tercampur dengan permintaan yang ditolak.

## Pemeriksaan tambahan

- **Navigasi dan aksesibilitas.** Ulangi alur utama dengan Tab, Shift+Tab, panah, Enter, dan Esc. Cek fokus dialog, penutupan panel profil, dan keterbacaan pada lebar 1280×720 serta skala Windows 125%.
- **Sesi dan gangguan koneksi.** Saat koneksi terputus, cek pesan dan kemampuan mencoba lagi. Setelah waktu habis pada simpan transaksi, periksa daftar sebelum mengulang agar tidak membuat transaksi ganda. Cek kembali bahwa form berisi data saat error dapat dipulihkan.
- **Usabilitas PRD §31.10.** Minta pengguna yang belum pernah memakai aplikasi menjalankan U01–U11 dengan panduan ini. Catat bagian yang memerlukan bantuan, kesalahan berulang, dan waktu penyelesaian.
- **Pencatatan hasil.** Isi status Lulus, Gagal, atau Belum diuji pada setiap baris. Untuk kegagalan, simpan langkah, waktu, lingkungan, pesan, nomor transaksi atau ID permintaan, serta bukti yang sudah disamarkan bila perlu.

## Temuan dari sesi Swing

| Lokasi | Masalah | Tingkat | Usulan perbaikan |
|---|---|---|---|
| Panel Profil, dialog hasil backup dan konfirmasi restore | Sisi kanan dialog keluar dari area terlihat. Tombol Lanjutkan dan Pulihkan Data terpotong. | Sedang | Posisikan dialog relatif ke MainFrame dan batasi posisinya ke area layar. |
| Laporan Stok, Keuntungan, Perubahan Harga | Nilai uang tampil seperti 7.2E+4 dan status stok tampil sebagai LOW. CSV keuntungan berisi angka desimal yang benar. | Sedang | Terapkan formatter Rupiah dan label status Indonesia pada renderer tabel. |
| Dashboard, Barang yang Perlu Dibeli | Barang bersatuan botol tampil sebagai 4 pcs dan tombol Catat Pembelian terpotong. | Sedang | Gunakan satuan barang dan sesuaikan lebar kolom aksi. |
| Mutasi Stok | Referensi tampil sebagai Penjualan #1 dan Pembelian #1. | Rendah | Tampilkan nomor transaksi sebagai referensi. |
| Data Barang, Pembelian Baru, Kategori dan Supplier | Aksi elipsis dan ringkasan total sebagian terpotong pada ukuran sesi uji. Badge master tampil sebagai ACTIVE. | Rendah | Sesuaikan tinggi baris dan area gulir serta pakai label Aktif. |