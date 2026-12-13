# design.md — Rancangan UI/UX Sistem Inventaris Bengkel

> Acuan: `PRD.md` v1.0 dan `AGENT.md`. Dokumen ini mengatur tampilan dan interaksi client **Java Swing**.
> Jika ada rancangan yang membutuhkan endpoint atau data di luar PRD, rancangan itu ditandai **[Menunggu PRD]** dan tidak diimplementasikan dulu.

---

## 1. Tujuan Desain

1. Pemilik bengkel bisa mencatat pembelian, penjualan, dan pemeriksaan stok **tanpa pelatihan panjang**.
2. Kondisi stok terbaca dalam hitungan detik: mana yang aman, mana yang menipis, dan mana yang habis.
3. Kesalahan input dicegah sebelum transaksi tersimpan, karena transaksi tidak bisa dihapus.
4. Semua halaman memakai pola yang sama, sehingga cukup dipelajari sekali.
5. Seluruh rancangan bisa dibangun dengan komponen Java Swing + FlatLaf, tanpa teknologi web.

---

## 2. Prinsip Desain

| Prinsip | Penerapan |
|---|---|
| **Seperti buku catatan, tapi lebih rapi** | Istilah sehari-hari bengkel: "Barang", "Jumlah", "Harga Beli", bukan "SKU", "Qty", "COGS". |
| **Satu halaman, satu tugas** | Halaman daftar untuk melihat dan mencari. Form untuk mencatat. Tidak dicampur. |
| **Data dulu, hiasan belakangan** | Foto hanya digunakan pada panel kiri login. Halaman kerja tetap memakai bidang warna sederhana dan mengutamakan angka serta tabel. |
| **Warna punya arti** | Kuning = stok rendah, merah = habis/bahaya, hijau = berhasil, biru = aksi utama. Warna tidak dipakai untuk hiasan. |
| **Warna tidak pernah sendirian** | Setiap warna status selalu disertai label teks ("Stok Rendah", "Habis"). |
| **Cegah, baru beri tahu** | Tombol simpan tidak bisa menghasilkan transaksi ganda. Stok kurang terlihat sebelum disimpan. |
| **Konfirmasi untuk hal yang tidak bisa dibatalkan** | Simpan transaksi, penyesuaian, nonaktifkan, dan pulihkan data selalu dikonfirmasi. |
| **Konsisten** | Posisi judul, tombol utama, filter, tabel, dan pagination sama di semua halaman. |

---

## 3. Karakter Visual Aplikasi

- Nama tampilan tetap **Inventaris Bengkel**. Tampilan memakai bahasa visual mint dengan aksen teal gelap, kartu statistik pastel, dan komponen membulat.
- Latar area kerja berupa gradasi mint diagonal. Sidebar dan panel dashboard memakai permukaan putih. Gunakan bayangan tipis pada panel melayang dan kartu statistik.
- Ikon outline SVG dari aset aplikasi menandai navigasi dan aksi. Ikon aksi tunggal memiliki nama aksesibel. Badge informasi selalu menyertakan label.
- Logo 36 px tampil di sidebar. Login memakai logo aplikasi dan foto inventaris pada panel kiri dengan overlay teal gelap 70%. Avatar aplikasi tampil bulat. Fallback logo memakai inisial IB, sedangkan fallback avatar memakai inisial pengguna.
- FlatLaf Light memakai tema `BengkelLaf` dan font sistem.

---

## 4. Warna Utama dan Warna Status

### 4.1 Warna dasar

| Token | Hex | Penggunaan |
|---|---|---|
| Primary | `#0E5A55` | Aksi utama, tautan, fokus |
| Primary hover | `#0B4A46` | Hover aksi utama |
| Primary dark | `#0B3B38` | Menu dan periode terpilih |
| Primary soft | `#DDF3F0` | Seleksi tabel dan informasi |
| Latar atas / tengah / bawah | `#F4FBFA` / `#EAF7F5` / `#E0F2EF` | Gradasi aplikasi |
| Permukaan | `#FFFFFF` | Panel dan tabel |
| Garis | `#DCEBE9` | Batas input dan panel |
| Garis tabel | `#E3EFED` | Garis horizontal tabel |
| Teks utama | `#10302E` | Judul, isi, angka |
| Teks sekunder | `#4F6B68` | Keterangan, header dan placeholder |
| Teks grup | `#587370` | Grup sidebar di atas putih |
| Teks redup | `#3E5552` | Navigasi, keterangan kartu pastel, angka stok nol |
| Teks nonaktif | `#8FA5A2` | Kontrol yang dinonaktifkan |
| Hover | `#F2FAF9` | Baris tabel dan kontrol |

### 4.2 Warna status

| Status | Teks | Latar |
|---|---|---|
| Berhasil / Aman | `#1E6B3A` | `#E3F4E8` |
| Stok Rendah | `#7A5200` | `#FFF3C4` |
| Habis / Gagal | `#A1271E` | `#FDE4E1` |
| Info | `#0E5A55` | `#DDF3F0` |
| Nonaktif | `#52606D` | `#EEF1F4` |
| Aksi bahaya | `#FFFFFF` | `#B42318` |

### 4.3 Pastel kartu statistik

| Kartu | Latar | Angka |
|---|---|---|
| Jenis Barang | `#BFE8E2` | `#10302E` |
| Stok Rendah | `#FCEBB0` | `#7A5200` |
| Stok Habis | `#F8CFCB` | `#A1271E` |
| Total Pembelian | `#D4D6F7` | `#10302E` |
| Total Penjualan | `#DDF2B8` | `#10302E` |
| Estimasi Keuntungan | `#C6EBD0` | `#1E6B3A` |

Gunakan `#3E5552` untuk keterangan di semua pastel agar rasio kontras tetap minimal 4,5:1. Angka stok rendah atau habis bernilai nol memakai warna yang sama dengan keterangan **Semua aman**.

### 4.4 Implementasi tema

Simpan warna di `UiColors` dan `BengkelLaf.properties`. Tema menerapkan fokus teal 2 px, input berbentuk pil, header tabel 36 px, baris 44 px, dan scrollbar bulat 10 px tanpa tombol panah. Gunakan token semantik untuk semua label status.

---

## 5. Tipografi

Gunakan font sistem melalui FlatLaf dengan fallback SansSerif. Dimensi tipografi mengikuti skala antarmuka.

| Gaya | Ukuran | Berat |
|---|---|---|
| Judul halaman | 22 px | Bold |
| Subjudul | 12 px | Regular |
| Judul panel | 15 px | Bold |
| Label kartu dan isi tabel | 13 px | Bold / Regular |
| Angka statistik | 28 px | Bold |
| Angka total transaksi | 22 px | Bold |
| Header tabel, badge, aksi kecil | 12 px | Bold |
| Keterangan | 12 px | Regular |

Angka, stok, dan uang rata kanan. Gunakan Rupiah dan tanggal Indonesia melalui formatter yang sama. Tampilkan desimal Rupiah bila nilainya memiliki pecahan.

---

## 6. Grid dan Spacing

Gunakan jarak 4, 8, 16, 24, dan 32 px. Padding area konten 24 px. Jarak antarkartu dan panel 16 px. Padding kartu 16 px dan bagian atas panel besar 20 px. Pada dashboard, gunakan inset horizontal ringkas di area tabel agar isi kolom memiliki ruang.

| Elemen | Ukuran pada 100% |
|---|---|
| Panel besar / statistik / dialog | Radius 24 / 22 / 20 px |
| Field dialog | Radius 12 px |
| Kontrol toolbar dan badge | Pil penuh |
| Input dan tombol utama | 40 px |
| Aksi kecil di sel | 30 px |
| Baris dan header tabel | 44 / 36 px |
| Sidebar dan topbar | Sekitar 220 / 56 px |

`SoftShadow` memakai tiga lapis transparan teal gelap dengan offset 2, 6, dan 14 px. Cache diulang saat dimensi, radius, atau skala berubah. Panel bersarang memakai permukaan sederhana. Ukuran komponen custom mengikuti `UIScale`. Susun komponen dengan layout manager Swing.

---

## 7. Ukuran Window dan Responsivitas

- Ukuran minimum: **1280 × 720** (`setMinimumSize`). Aplikasi dibuka dalam keadaan **maximized**.
- Lebar konten mengikuti window. Tabel melebar; kolom teks panjang (nama barang) menyerap sisa ruang.
- Di bawah lebar 1440 px:
  - Kartu dashboard turun dari 3 kolom × 2 baris menjadi tetap 3 kolom dengan angka lebih kecil (22 px).
  - Kolom tabel yang kurang penting memotong teks dengan "…" dan menampilkan teks lengkap di tooltip.
- Tabel lebar memakai `JScrollPane` dengan scroll horizontal hanya bila kolom tidak muat setelah pemotongan.
- Dialog form berukuran tetap (lebar 560 px), selalu di tengah window utama.
- Tampilan diuji pada 1280×720 (skala 100%), 1366×768 (100%), dan 1920×1080 (125%).

---

## 8. Struktur Layout Utama

```text
┌────────────┬──────────────────────────────────────────────────────┐
│            │ TOPBAR (56 px): judul halaman · tanggal · koneksi · akun │
│  SIDEBAR   ├──────────────────────────────────────────────────────┤
│  (220 px)  │ KONTEN (padding 24 px, CardLayout)                    │
│            │  ┌ Header aksi halaman (tanpa judul ulang) ─────────┐ │
│            │  ├ Baris filter & pencarian                          ┤ │
│            │  ├ Isi: tabel / form / kartu                         ┤ │
│            │  └ Footer: pagination / total / tombol aksi          ┘ │
└────────────┴──────────────────────────────────────────────────────┘
```

Swing: `MainFrame` (`JFrame`) memakai sidebar kiri, topbar utara, dan panel konten `CardLayout`. Judul/subjudul hanya muncul pada topbar. Setiap halaman `BasePagePanel` memakai area aksi opsional, filter, isi, dan footer.

---

## 9. Struktur Sidebar

```text
 [Logo] Inventaris Bengkel
        Sistem Bengkel
 ─────────────────────
 RINGKASAN
   Dashboard
 TRANSAKSI
   Penjualan
   Pembelian
 STOK
   Mutasi Stok
   Penyesuaian Stok
 DATA MASTER
   Data Barang
   Kategori
   Supplier
 LAPORAN
   Laporan
 ─────────────────────
 v1.0
```

- Penjualan tetap berada di urutan pertama grup Transaksi. Urutan, label, dan izin menu mengikuti struktur di atas.
- Sidebar putih melayang dengan radius 24 px, margin luar 12 px, dan lebar total sekitar 220 px. Header menampilkan logo 36 px, nama aplikasi, dan tagline.
- Item navigasi setinggi 46 px. Ikon outline 18 px berada di lingkaran 30 px. Item normal memakai teks teal redup, hover memakai latar mint muda, dan item aktif memakai pil teal gelap dengan teks putih. Fokus keyboard memiliki garis 2 px.
- Judul grup kapital 11 px. Satu `ButtonGroup` mempertahankan pilihan menu. Footer menampilkan `v1.0`, sedangkan aksi keluar tersedia dari profil.
- Operator memakai menu Dashboard, Penjualan, dan Data Barang sesuai rancangan hak akses.

---

## 10. Struktur Topbar

| Elemen | Isi dan tampilan |
|---|---|
| Kiri | Judul halaman 22 px bold dan subjudul |
| Kanan | Tanggal, pil status koneksi, dan chip profil |
| Status koneksi | Titik 8 px dan teks **Terhubung** atau **Tidak terhubung**, dengan warna status semantik |
| Profil | Pil putih berbingkai lembut, avatar bulat 32 px, nama, role, dan chevron |

Topbar transparan mengikuti gradasi aplikasi. Chip profil membuka panel kanan dengan sudut kiri 20 px dan lebar 400 px. Area di belakang diredupkan. Klik area redup, tombol tutup, atau Esc untuk menutup. Fokus kembali ke chip profil. Cadangan dan pemulihan tampil untuk Admin, dan semua role dapat keluar melalui panel ini.

---

## 11. Struktur Dashboard

Data berasal dari `GET /api/dashboard/summary`.

**Pemilih periode.** Kontrol pil berisi **Hari ini**, **7 hari**, **Bulan ini**, dan **Pilih tanggal**. Bulan ini menjadi pilihan awal. Rentang tanggal dan tombol bulat **Muat ulang** berada setelah pilihan. Ikon muat ulang berputar saat permintaan berjalan.

**Kartu statistik.** Urutan grid tiga kolom kali dua baris adalah Jenis Barang, Stok Rendah, Stok Habis, Total Pembelian, Total Penjualan, dan Estimasi Keuntungan. Nilai dan navigasi memakai data serta alur dashboard yang sudah ada.

**Panel bawah.** Barang yang Perlu Dibeli di kiri dan Transaksi Terbaru di kanan, dengan rasio 60:40, tinggi sama, dan tautan **Lihat semua**. Masing-masing menampilkan paling banyak lima baris. Kolom stok dan total rata kanan. Status berada di tengah sel. Tombol **Catat Pembelian** memiliki kolom minimum 140 px. Nomor transaksi dan tanggal mendapat ruang sesuai lebar viewport, serta tooltip bila teks melebihi lebar kolom.

---

## 12. Halaman Data Barang

**Header:** "Data Barang" · tombol utama `Tambah Barang`.

**Filter:** pencarian "Cari kode atau nama barang", combo box Kategori, Supplier, Status stok (Semua, Aman, Stok Rendah, Habis), Tampilkan (Aktif, Nonaktif, Semua), tombol `Reset`.

**Tabel barang:**

| Kolom | Lebar | Rata | Isi |
|---|---|---|---|
| Kode Barang | 100 | Kiri | `OLI-001` |
| Nama Barang | fleksibel (min. 180) | Kiri | Nama barang (satuan ditampilkan di kolom Stok) |
| Kategori | 110 | Kiri | Nama kategori |
| Supplier | 130 | Kiri | Supplier pembelian terakhir, "—" jika belum pernah dibeli |
| Harga Beli | 105 | Kanan | Harga beli terakhir |
| Harga Jual | 105 | Kanan | Harga jual |
| Stok | 80 | Kanan | `4 botol` |
| Stok Min. | 70 | Kanan | `5` |
| Status | 105 | Tengah | Badge: Aman / Stok Rendah / Habis / Nonaktif |
| Aksi | 120 | Tengah | `Ubah` + menu `Lainnya` |

Menu `Lainnya`: "Lihat mutasi stok", "Lihat riwayat harga", "Sesuaikan stok", "Nonaktifkan" / "Aktifkan". **Tidak ada aksi Hapus.**

Catatan data: entitas `products` di PRD tidak memiliki kolom supplier. Kolom Supplier diisi dari **pembelian terakhir** barang tersebut melalui field turunan `namaSupplierTerakhir` pada respons barang. Nilainya "—" jika barang belum pernah dibeli. Tidak menambah kolom database atau endpoint.

**Form Tambah/Ubah Barang (dialog 560 px):**

| Field | Komponen | Aturan |
|---|---|---|
| Kode Barang* | `JTextField` | Huruf besar otomatis, unik. Terkunci saat ubah. |
| Nama Barang* | `JTextField` | Maks. 100 karakter |
| Kategori* | `JComboBox` | Hanya kategori aktif |
| Satuan* | `JComboBox` editable | Saran: pcs, botol, unit, set, liter |
| Harga Beli* | Input uang | ≥ 0 |
| Harga Jual* | Input uang | ≥ 0. Jika < harga beli: peringatan kuning "Harga jual lebih rendah dari harga beli" |
| Stok Minimum* | `JSpinner` | ≥ 0. Keterangan: "Peringatan muncul saat stok sama atau di bawah angka ini" |
| Stok saat ini | Label baca-saja | Hanya saat ubah. Teks: "Ubah stok melalui Penyesuaian Stok" |

Saat ubah harga, tampilkan info biru: "Perubahan harga akan tercatat di riwayat harga."
Barang baru dibuat dengan stok `0`. Setelah tersimpan, admin memasukkan jumlah fisik awal melalui Penyesuaian Stok dengan alasan yang menjelaskan bahwa ini adalah stok awal. Form barang tidak menyediakan input stok.
Setelah barang baru berhasil dibuat, sediakan aksi `Catat Stok Awal` yang membuka Penyesuaian Stok dengan barang tersebut sudah dipilih.

---

## 13. Halaman Kategori

- Header: "Kategori Barang" · `Tambah Kategori`.
- Filter: pencarian nama, combo box Tampilkan (Aktif/Nonaktif/Semua).
- Tabel: Nama Kategori · Status · Aksi (`Ubah`, `Nonaktifkan`/`Aktifkan`).
- Form dialog kecil (400 px): Nama Kategori* dan Status.
- Nama kategori duplikat: pesan di bawah field "Kategori 'Oli' sudah ada".
- Menonaktifkan kategori dilakukan lewat `PUT` dengan status, sesuai AGENT.md.

---

## 14. Halaman Supplier

- Header: "Supplier" · `Tambah Supplier`.
- Filter: pencarian nama atau telepon, combo box Tampilkan.
- Tabel: Nama Supplier · Telepon · Alamat (dipotong, tooltip lengkap) · Status · Aksi (`Ubah`, `Nonaktifkan`/`Aktifkan`). Aksi `Lihat pembelian` ditambahkan bersama fitur Pembelian.
- Form dialog: Nama Supplier*, Telepon, Alamat (`JTextArea` 3 baris), Status.
- Supplier nonaktif tidak muncul di pilihan form pembelian baru.

---

## 15. Halaman Pembelian

Dua tampilan dalam satu menu (`CardLayout`): **Daftar Pembelian** dan **Pembelian Baru**.

**Daftar Pembelian**
- Header: "Pembelian" · `Pembelian Baru`.
- Filter: periode tanggal, combo box Supplier, pencarian nomor transaksi.
- Tabel: No. Transaksi · Tanggal · Supplier · Jumlah Barang · Total · Status · Aksi (`Lihat`).
- Detail pembelian dibuka dalam dialog baca-saja.

**Pembelian Baru — pola master-detail**

1. **Informasi transaksi (atas):** Supplier* (combo dengan pencarian), Tanggal* (default hari ini), No. Transaksi (teks abu "Dibuat otomatis setelah disimpan").
2. **Input barang (tengah atas):** Barang (combo pencarian kode/nama), Jumlah, Harga Beli (default harga beli terakhir), tombol `Tambah ke Daftar`.
3. **Daftar item (tengah):** No · Kode · Nama Barang · Satuan · Jumlah · Harga Beli · Subtotal · tombol teks `Hapus item`. Jumlah dan harga bisa diubah langsung di tabel.
4. **Ringkasan (bawah kanan):** Jumlah jenis barang, **Total Pembelian** (22 px bold).
5. **Tombol (bawah):** `Batal` (sekunder, kiri) · `Simpan Pembelian` (utama, kanan) · `Cetak` (muncul setelah tersimpan, hanya jika fitur cetak diaktifkan).

Perilaku:
- Barang yang sama ditambahkan dua kali → jumlah digabung, bukan baris baru.
- Harga beli berbeda dari harga terakhir → keterangan teks "Harga terakhir Rp 48.000. Perubahan akan tercatat."
- Total di layar adalah perkiraan. Setelah tersimpan, layar menampilkan total dari server.

---

## 16. Halaman Penjualan

Sama dengan Pembelian: **Daftar Penjualan** dan **Penjualan Baru**.

**Daftar Penjualan:** No. Transaksi · Tanggal · Jumlah Barang · Total · Keuntungan · Status · Aksi (`Lihat`).

**Penjualan Baru — pola master-detail**

1. **Informasi transaksi:** Tanggal* (default sekarang), No. Transaksi (otomatis).
2. **Input barang:** Barang (pencarian), label **Stok tersedia: 12 botol**, Jumlah, Harga Jual (default harga jual barang), `Tambah ke Daftar`.
3. **Daftar item:** No · Kode · Nama Barang · Stok Tersedia · Jumlah · Harga Jual · Subtotal · Hapus.
4. **Ringkasan:** Total Penjualan (besar), Estimasi Modal, Estimasi Keuntungan (hijau; merah jika negatif).
5. **Tombol:** `Batal` · `Simpan Penjualan`.

Perilaku:
- Barang habis tetap tampil di pencarian dengan badge "Habis", tetapi tidak bisa ditambahkan.
- Jumlah > stok tersedia → sel Jumlah merah + pesan di bawah tabel "Stok Oli Motor 1L hanya 4 botol". `Simpan Penjualan` tidak aktif sampai diperbaiki.
- Harga jual < harga beli → baris bertint kuning dan konfirmasi tambahan saat simpan.
- Jika server menolak karena stok berubah (`INSUFFICIENT_STOCK`), form **tidak dikosongkan**, baris bermasalah disorot, dan stok tersedia dimuat ulang.

Cetak nota tidak termasuk MVP sesuai keputusan PRD bagian 30. Tombol cetak nota disembunyikan pada alur penjualan; tombol cetak pembelian juga tidak ditampilkan.

---

## 17. Halaman Mutasi Stok

Subjudul: "Riwayat keluar-masuk setiap barang". Halaman baca-saja.

- Filter: periode, combo box Barang, Kategori, Jenis (Pembelian, Penjualan, Penyesuaian), tombol `Ekspor CSV`.
- Tabel: Tanggal · Kode · Nama Barang · Jenis · No. Transaksi · **Masuk** · **Keluar** · Stok Sebelum · Stok Sesudah · Oleh.
- Masuk ditulis hijau dengan tanda `+`, keluar merah dengan tanda `−`.
- Pemakai cukup membaca "Masuk/Keluar"; istilah teknis `PURCHASE_IN`, `SALE_OUT`, dll. tidak pernah tampil.

| Nilai sistem | Label di layar |
|---|---|
| `PURCHASE_IN` | Pembelian |
| `SALE_OUT` | Penjualan |
| `ADJUSTMENT_IN` / `ADJUSTMENT_OUT` | Penyesuaian |
| `CANCELLATION_IN` / `CANCELLATION_OUT` | Pembatalan (setelah tersedia di PRD) |

---

## 18. Halaman Penyesuaian Stok

Subjudul: "Samakan stok di aplikasi dengan hitungan fisik di rak".

**Daftar Penyesuaian:** Tanggal · Barang · Stok Sistem · Stok Fisik · Selisih · Alasan · Oleh. Tombol `Penyesuaian Baru`.

**Form Penyesuaian (panel kanan atau dialog):**

| Field | Komponen | Keterangan |
|---|---|---|
| Barang* | Combo pencarian | |
| Stok di aplikasi | Label baca-saja | Diisi otomatis setelah barang dipilih |
| Stok hasil hitung* | `JSpinner` ≥ 0 | |
| Selisih | Label otomatis | `+2` hijau, `−1` merah, `0` abu-abu |
| Alasan* | Combo editable + teks | Saran: "Stok opname rutin", "Barang rusak", "Barang hilang", "Salah catat" |

Selisih 0 → info abu: "Stok sama. Penyesuaian tetap dicatat sebagai hasil pemeriksaan."

Konfirmasi sebelum simpan menampilkan: nama barang, stok lama → stok baru, alasan.

---

## 19. Halaman Laporan

Satu halaman dengan tab (`JTabbedPane`):

| Tab | Sumber | Isi ringkas |
|---|---|---|
| Stok | `/api/reports/stock` | Semua stok, filter status Aman/Stok Rendah/Habis |
| Pembelian | `/api/reports/purchases` | Pembelian per periode, total per supplier |
| Penjualan | `/api/reports/sales` | Penjualan per periode |
| Keuntungan | `/api/reports/profit` | Total penjualan, modal, keuntungan per periode |
| Perubahan Harga | `/api/price-histories` | Barang, jenis harga (Beli/Jual), harga lama → baru, tanggal, sumber, oleh |

Laporan mutasi stok ada di halaman Mutasi Stok (tombol Ekspor CSV yang sama).

Setiap tab: baris filter (periode, barang, kategori, supplier sesuai konteks) → tombol `Tampilkan` → kartu ringkasan kecil → tabel pratinjau → tombol `Ekspor CSV`.

Ekspor membuka `JFileChooser` dengan nama file usulan `laporan-penjualan-2026-12.csv`. Setelah selesai, notifikasi hijau dengan tombol "Buka Folder".

Kolom harga, total, modal, dan keuntungan pada tabel pratinjau memakai format Rupiah dan rata kanan. CSV menyimpan angka desimal untuk diolah kembali.

---

## 20. Panel Profil

Kepala panel memuat tombol ✕, avatar aplikasi 64 px, nama pengguna bold, dan role. Konten dapat digulir. Kartu berjudul 15 px bold dengan jarak 16 px. Tombol merah `Keluar` dengan ikon menempel di dasar panel.

- **Cadangkan & Pulihkan Data (Admin).** `Cadangkan Sekarang` menjalankan permintaan ke server lalu menampilkan nama file, ukuran, dan waktu. Panel menampilkan hingga lima cadangan terbaru yang dibuat dari komputer ini untuk server aktif. Riwayat hanya berisi metadata dan disimpan di folder data pengguna. File SQL berada di server.
- **Pulihkan Data (Admin).** Peringatan kuning menjelaskan bahwa data saat ini akan diganti. Klik kartu cadangan untuk mengisi nama file, atau masukkan nama file server secara manual. Tombol merah `Pulihkan Data` meminta dua konfirmasi. Selama permintaan berjalan, tampil dialog `Sedang memproses… Mohon tunggu` tanpa tombol tutup, kemudian notifikasi hasil.

Daftar pengguna dan penggantian kata sandi menunggu dukungan PRD.

Tautan `Pengaturan server` di layar Login membuka dialog alamat server dan tiga batas waktu dalam detik. `Simpan` menulis `client.properties` di folder data pengguna.

---

## 21. Komponen Tabel

Gunakan `JTable`, `AbstractTableModel`, dan renderer bersama `TableStyle`. Header 36 px memakai teks 12 px bold, padding dan perataan yang sama dengan isi. Baris 44 px memakai teks 13 px, isi terpusat vertikal, garis horizontal tipis, dan seleksi mint. Kolom angka, Rupiah, dan stok rata kanan.

Badge dan aksi tabel berada di tengah sel. Aksi terlihat sebagai pil kecil 30 px. Tabel dashboard mengisi viewport dan memberi ruang minimum pada kolom aksi. Teks yang melebihi lebar kolom tampil dengan elipsis dan tooltip lengkap. Jika lebar minimum gabungan kolom melampaui viewport, tabel bisa digulir horizontal.

Pertahankan pencarian, sorting melalui server, pagination, serta aksi lihat dan ubah pada halaman masing-masing. Gunakan scrollbar tipis tanpa tombol panah.

---

## 22. Komponen Form

- Label di kiri (140 px, rata kanan) untuk dialog; label di atas field untuk panel transaksi yang lebar.
- Field wajib diberi tanda `*` merah dan keterangan "* wajib diisi" di bagian atas form.
- **Input uang (`MoneyField`):** `JFormattedTextField` berbasis `BigDecimal`, awalan "Rp", pemisah ribuan titik, rata kanan, hanya menerima angka.
- **Input tanggal:** date picker (LGoodDatePicker, atau `JSpinner` dengan `SpinnerDateModel` jika tidak menambah library), format `dd/MM/yyyy`.
- **Pencarian barang:** combo yang bisa diketik; hasil menampilkan `Kode — Nama (stok satuan)`.
- Urutan Tab mengikuti urutan visual. Enter di field terakhir baris input barang = `Tambah ke Daftar`.
- Form yang belum disimpan → saat pindah halaman muncul "Data belum disimpan. Tinggalkan halaman ini?"

---

## 23. Komponen Tombol

| Varian | Tampilan | Penggunaan |
|---|---|---|
| Utama | Pil teal dengan teks putih | Simpan, tambah, tampilkan |
| Sekunder | Pil putih dengan garis lembut | Batal, reset, ekspor |
| Bahaya | Pil merah dengan teks putih | Nonaktifkan dan pulihkan data |
| Tautan | Teks teal bold dengan hover mint | Lihat semua |
| Aksi tabel | Pil putih kecil dengan garis teal | Ubah, lihat, catat pembelian |

Gunakan satu tombol utama per area dan pertahankan posisi tombol pada susunan form. Ikon aksi tunggal memiliki nama aksesibel. Kelompok tombol memakai fokus yang terlihat dari keyboard. Tombol transaksi tetap dinonaktifkan saat proses simpan. Dialog bahaya menempatkan fokus awal sesuai alur konfirmasi.

---

## 24. Komponen Dialog Konfirmasi

Swing: `JDialog` modal kustom `ConfirmDialog` (bukan `JOptionPane` polos) agar tampilan seragam.

```text
┌─────────────────────────────────────────────┐
│ Simpan penjualan?                            │
│                                             │
│ 3 barang · Total Rp 270.000                 │
│ Stok barang akan berkurang dan transaksi     │
│ tidak dapat dihapus setelah disimpan.        │
│                                             │
│                     [ Periksa Lagi ] [ Simpan ] │
└─────────────────────────────────────────────┘
```

- Judul berupa pertanyaan singkat. Isi menyebut **akibatnya**.
- Tombol menyebut aksinya ("Simpan", "Nonaktifkan"), bukan "Ya/Tidak".
- `Esc` = batal. Dialog bahaya memakai tombol merah dan fokus awal di Batal.

Konfirmasi wajib: simpan pembelian, simpan penjualan, simpan penyesuaian, nonaktifkan data, pulihkan data, keluar aplikasi, meninggalkan form yang belum disimpan.

Pemulihan menampilkan dampak dan nama file terlebih dahulu. Dialog kedua mengaktifkan `Pulihkan Data` setelah pengguna mengetik `PULIHKAN` secara persis. Batal, ✕, atau Esc pada salah satu langkah membatalkan permintaan.

Dialog konfirmasi, progres, dan hasil pencadangan atau pemulihan diposisikan di tengah jendela utama.

---

## 25. Komponen Notifikasi

| Jenis | Bentuk | Durasi | Contoh |
|---|---|---|---|
| Berhasil | Toast hijau, kanan atas konten | 4 detik, bisa ditutup | "Penjualan PJ-20261210-000042 tersimpan" |
| Info | Toast biru | 4 detik | "Data diperbarui" |
| Peringatan | Banner kuning di atas form | Sampai kondisi hilang | "Ada 2 barang dengan harga jual di bawah harga beli" |
| Gagal | Dialog merah (modal) atau banner merah di form | Sampai ditutup | "Penjualan belum tersimpan. Stok Busi Standar tidak cukup." |

- Toast dibuat dengan `JLayeredPane` pada window utama + `javax.swing.Timer`; tidak mencuri fokus.
- Notifikasi gagal **tidak pernah** hilang sendiri.
- Teks notifikasi: apa yang terjadi + apa yang harus dilakukan. Tanpa kode error teknis atau stack trace.

---

## 26. Komponen Badge Status Stok

| Label | Kondisi |
|---|---|
| Aman | `stok > stokMinimum` |
| Stok Rendah | `0 < stok <= stokMinimum` |
| Habis | `stok = 0` |
| Nonaktif | Status barang `INACTIVE` |

Badge berbentuk pil 24 px, padding 10 px, dan teks 12 px bold. Pusatkan badge horizontal dan vertikal dalam sel. `StockBadgeRenderer` memakai stok dan status dari server. Badge Pembelian memakai hijau semantik, sedangkan Penjualan memakai pink semantik.

---

## 27. Komponen Kartu Statistik

Gunakan `StatCard` dengan radius 22 px, tinggi sekitar 112 px, latar pastel semantik, dan bayangan lembut. Ikon outline 16 px berada dalam lingkaran putih 30 px. Label ada di kanan ikon, disusul angka 28 px dan keterangan di bawah. Grid tetap tiga kolom kali dua baris. Hover mencerahkan latar, fokus keyboard terlihat, dan Enter atau Spasi menjalankan aksi kartu. Tampilkan **…** saat data dimuat.

---

## 28. Komponen Filter dan Pencarian

```text
[Cari kode atau nama barang      ] [Kategori ] [Supplier ] [Status stok ] [Reset]
```

- Pencarian berjalan otomatis 400 ms setelah berhenti mengetik, atau saat Enter.
- Filter combo langsung diterapkan saat dipilih dan kembali ke halaman 1.
- Filter aktif ditandai latar `primary-soft`. `Reset` hanya aktif jika ada filter.
- Filter periode: combo preset (Hari ini, 7 hari, Bulan ini, Bulan lalu, Pilih tanggal) yang membuka dua date picker.
- Pilihan filter dan halaman dipertahankan saat pengguna kembali ke halaman yang sama dalam satu sesi.

---

## 29. Empty State

Tampil di area tabel, rata tengah, tanpa ilustrasi.

| Kondisi | Judul | Keterangan | Aksi |
|---|---|---|---|
| Belum ada data | "Belum ada barang" | "Tambahkan barang pertama agar stok bisa dicatat." | `Tambah Barang` |
| Pencarian kosong | "Barang tidak ditemukan" | "Coba kata kunci lain atau hapus filter." | `Reset Filter` |
| Daftar item transaksi kosong | "Belum ada barang di daftar" | "Pilih barang di atas lalu klik Tambah ke Daftar." | — |
| Tidak ada stok rendah | "Semua stok aman" | "Tidak ada barang yang perlu dibeli saat ini." | — |

---

## 30. Loading State

| Situasi | Tampilan |
|---|---|
| Memuat halaman/tabel | Overlay tipis di area tabel + `JProgressBar` indeterminate + teks "Memuat data…" |
| Menyimpan | Tombol `Menyimpan…` nonaktif, form terkunci, kursor tunggu |
| Laporan, cadangkan, pulihkan | Dialog kecil "Sedang memproses… Mohon tunggu", tanpa tombol tutup |
| Kartu dashboard | Angka "…" per kartu, tabel dengan overlay |

- Semua request berjalan di `SwingWorker`; UI tidak boleh membeku.
- Loading di bawah 300 ms tidak menampilkan overlay agar tidak berkedip.

---

## 31. Error State

| Kondisi | Tampilan | Aksi |
|---|---|---|
| Gagal memuat tabel | Panel di area tabel: "Data gagal dimuat." + alasan singkat | `Coba Lagi` |
| Server tidak terhubung | Status topbar merah + banner "Tidak dapat terhubung ke server. Pastikan aplikasi server berjalan." | `Coba Lagi` |
| Waktu habis saat menyimpan transaksi | Dialog: "Server tidak merespons. Periksa daftar transaksi sebelum menyimpan ulang agar tidak tercatat dua kali." | `Buka Daftar Transaksi` |
| Sesi berakhir | Dialog "Sesi berakhir, silakan masuk kembali" → layar Masuk | `Masuk` |
| Tidak punya akses | "Anda tidak memiliki akses ke fitur ini" | `Kembali` |
| Kesalahan server | "Terjadi kesalahan pada server. Hubungi pengelola sistem." | `Tutup` |

Data form **tidak pernah hilang** karena error. Pengguna cukup memperbaiki dan menyimpan ulang.

---

## 32. Validasi Form

- Validasi di client hanya membantu; keputusan akhir tetap dari server.
- Waktu validasi: saat field ditinggalkan (focus lost) dan saat tombol simpan ditekan.
- Field salah: garis merah (`FlatClientProperties.OUTLINE = "error"`) + pesan 12 px merah di bawah field.
- Saat simpan gagal validasi: fokus pindah ke field salah pertama, dan banner merah di atas form merangkum jumlah kesalahan.
- Error dari server (`errors[].field`) dipetakan ke field yang sama.

| Field | Pesan |
|---|---|
| Wajib kosong | "Nama barang wajib diisi" |
| Kode duplikat | "Kode barang OLI-001 sudah digunakan" |
| Harga negatif | "Harga tidak boleh kurang dari 0" |
| Jumlah ≤ 0 | "Jumlah harus lebih dari 0" |
| Stok tidak cukup | "Stok Busi Standar hanya 3 pcs" |
| Supplier belum dipilih | "Pilih supplier terlebih dahulu" |
| Item kosong | "Tambahkan minimal satu barang" |
| Alasan penyesuaian kosong | "Tuliskan alasan penyesuaian" |
| Tanggal tidak valid | "Format tanggal tidak sesuai (contoh 10/12/2026)" |

---

## 33. Alur Navigasi Pengguna

```text
Masuk ──  Dashboard
            ├─  Kartu Stok Rendah/Habis ─  Data Barang (terfilter) ─  Ubah / Sesuaikan stok
            ├─  "Catat Pembelian" (barang perlu dibeli) ─  Pembelian Baru (item terisi)
            ├─  Transaksi Terbaru ─  Detail transaksi
            └─  Sidebar ─  halaman mana pun
Data Barang ─  Lainnya ─  Mutasi Stok (terfilter barang) / Laporan Perubahan Harga (terfilter)
Penjualan Baru / Pembelian Baru ─  Simpan ─  notifikasi ─  form kosong baru (siap transaksi berikutnya)
Chip profil ─  Panel profil ┬─  Admin ─  Cadangkan Sekarang ─  hasil
                            ├─  Admin ─  Pulihkan Data ─  konfirmasi ─  ketik PULIHKAN ─  hasil
                            └─  Keluar ─  konfirmasi ─  Login
Login ─  Pengaturan server ─  Koneksi Server
```

- Setiap halaman dapat dicapai maksimal **2 klik** dari mana pun.
- Pindah halaman dari form yang belum disimpan selalu dikonfirmasi.
- Shortcut global: `Ctrl+S` simpan, `Esc` tutup dialog, `Enter` cari, `F2` buka Penjualan Baru, `F3` buka Pembelian Baru.

---

## 34. Alur Pembelian

```text
1. Sidebar ▸ Pembelian ▸ [Pembelian Baru]
2. Pilih Supplier, periksa Tanggal
3. Cari barang ▸ isi Jumlah ▸ periksa Harga Beli ▸ [Tambah ke Daftar]   (ulangi)
4. Periksa daftar item dan Total Pembelian di bawah
5. [Simpan Pembelian] ▸ Dialog: "Simpan pembelian? 2 barang · Rp 1.250.000. Stok akan bertambah."
6. [Simpan] ▸ tombol "Menyimpan…"
7a. Berhasil ▸ toast hijau "Pembelian PB-20261210-000015 tersimpan" ▸ tampilkan nomor & total dari server
      ▸ [Pembelian Baru]
7b. Gagal validasi ▸ field disorot, form tetap terisi
7c. Waktu habis ▸ dialog cek daftar transaksi sebelum simpan ulang
```

---

## 35. Alur Penjualan

```text
1. F2 atau Sidebar ▸ Penjualan ▸ [Penjualan Baru]
2. Periksa Tanggal
3. Cari barang ▸ lihat "Stok tersedia" ▸ isi Jumlah ▸ periksa Harga Jual ▸ [Tambah ke Daftar]   (ulangi)
   └ Jumlah > stok ▸ sel merah + pesan, tombol Simpan tidak aktif
4. Periksa Total, Estimasi Modal, Estimasi Keuntungan
5. [Simpan Penjualan]
   └ Ada harga jual < harga beli ▸ konfirmasi tambahan "Ada barang dijual rugi. Lanjutkan?"
6. Dialog: "Simpan penjualan? 3 barang · Rp 270.000. Stok akan berkurang."
7a. Berhasil ▸ toast hijau ▸ nomor, total, dan keuntungan dari server ▸ [Penjualan Baru]
7b. Server menolak stok ▸ dialog merah "Stok Busi Standar tinggal 3 pcs" ▸ baris disorot, stok dimuat ulang
7c. Waktu habis ▸ dialog cek daftar penjualan sebelum simpan ulang
```

---

## 36. Aksesibilitas

- Kontras teks minimal 4,5 : 1.
- Status tidak hanya dengan warna: selalu memiliki label teks; ikon outline hanya mendampingi kontrol dan navigasi.
- Semua fungsi dapat dijalankan dengan keyboard: Tab/Shift+Tab, Enter, Esc, Spasi, panah di tabel dan menu.
- Indikator fokus jelas (garis biru 2 px dari FlatLaf).
- Mnemonic label (`setDisplayedMnemonic`) untuk field utama, misalnya Alt+B untuk Barang.
- Semua kontrol memiliki nama aksesibel; label tombol terlihat dan dapat dioperasikan dengan keyboard.
- Target klik minimal 28×28 px.
- Mendukung skala tampilan Windows 125% dan 150% tanpa teks terpotong.
- Pesan memakai kalimat sederhana dan aktif.

---

## 37. Aturan Konsistensi UI

### 37.1 Daftar istilah

| Gunakan | Jangan gunakan |
|---|---|
| Barang | Item, Produk, SKU |
| Jumlah | Qty, Kuantitas |
| Harga Beli / Harga Jual | Cost, Price, HPP |
| Estimasi Keuntungan | Profit, Margin |
| Stok Minimum | Reorder point, Safety stock |
| Mutasi Stok | Stock movement, Log stok |
| Penyesuaian Stok | Adjustment, Opname (boleh di keterangan) |
| Nonaktifkan / Aktifkan | Hapus, Delete, Archive |
| Simpan / Batal | OK / Cancel, Submit |
| Masuk / Logout | Login / Keluar |
| Cadangkan Data / Pulihkan Data | Backup / Restore |
| Supplier | Vendor, Pemasok (pilih satu: Supplier) |

### 37.2 Aturan

1. Setiap halaman mewarisi `BasePagePanel`: aksi opsional → filter → isi → footer. Judul halaman hanya berada di topbar.
2. Tombol utama selalu kanan atas (halaman daftar) atau kanan bawah (form).
3. Satu tombol utama per area.
4. Format uang, tanggal, dan badge hanya dari `MoneyFormatter`, `DateFormatter`, `StockBadgeRenderer`.
5. Warna hanya dari `UiColors` dan tema `BengkelLaf`.
6. Pesan konfirmasi dan notifikasi memakai pola kalimat bagian 24–25.
7. Tidak ada aksi "Hapus" untuk data master atau transaksi.
8. Angka yang tersimpan selalu angka dari server; angka di form diberi label "perkiraan" bila belum disimpan.

---

## 38. Contoh Wireframe Berbasis Teks

### 38.1 Masuk

```text
┌──────────────────────────────┬────────────────────────────────┐
│                              │                                │
│       (foto inventaris)      │         ┌──────────────┐       │
│       overlay sidebar 70%    │         │    [logo]    │       │
│                              │         │    Masuk     │       │
│  [logo] Inventaris Bengkel   │         │   Keterangan │       │
│  Stok rapi, operasional      │         │              │       │
│  lebih lancar.               │         │ Nama Pengguna│       │
│                              │         │ [            ]       │
│                              │         │ Kata Sandi   │       │
│                              │         │ [••••••••     ]      │
│                              │         │ [pesan error]        │
│                              │         │ [    Masuk   ]       │
│                              │         │ Pengaturan server    │
└──────────────────────────────┴─────────┴──────────────┴───────┘

Kartu login 400 × 500 px, padding 32 px, radius 12 px, bayangan sangat tipis, dan tepat di tengah panel kanan. Input dan tombol setinggi 40 px; label berada di atas field. Error tersembunyi sampai terjadi kegagalan. Enter dari field kata sandi mengirim login; selama request berlangsung input dikunci dan tombol bertuliskan "Memproses…".
```

### 38.2 Dashboard

```text
+----------------------+--------------------------------------------------------------+
| [logo] Inventaris    | Dashboard                tanggal  Terhubung  [avatar Admin v] |
|        Sistem Bengkel| Ringkasan stok dan transaksi                                 |
| RINGKASAN            | [Hari ini][7 hari][Bulan ini][Pilih tanggal] rentang  Muat ulang|
|  Dashboard           | +------------------+ +------------------+ +------------------+ |
| TRANSAKSI            | | Icon  Jenis Barang| | Icon  Stok Rendah| | Icon  Stok Habis | |
|  Penjualan           | |        124        | |        9         | |        2         | |
|  Pembelian           | +------------------+ +------------------+ +------------------+ |
| STOK                 | +------------------+ +------------------+ +------------------+ |
|  Mutasi Stok         | | Total Pembelian  | | Total Penjualan  | | Estimasi Untung  | |
|  Penyesuaian Stok    | +------------------+ +------------------+ +------------------+ |
| DATA MASTER          | +----------------------------------+ +------------------+ |
|  Data Barang         | | Barang yang Perlu Dibeli         | | Transaksi Terbaru|
|  Kategori            | | Kode Nama Stok Min Status Aksi  | | Jenis No Tgl Total|
|  Supplier            | +----------------------------------+ +------------------+ |
| LAPORAN              | v1.0                                                         |
|  Laporan             |                                                              |
+----------------------+--------------------------------------------------------------+
```

Dashboard menampilkan ringkasan API pada kartu pastel dengan ikon melingkar. Gradasi mint menyatukan header dan area kerja. Sidebar putih memakai menu aktif berbentuk pil teal gelap. Dua panel putih di bawah kartu mempertahankan posisi dan rasio 60:40. Panel profil memuat tombol `Keluar` dan bagian cadangan untuk Admin.
### 38.3 Data Barang

```text
┌──────────────────────────────────────────────────────────────────────────────────────────┐
│ Data Barang                                                         [Tambah Barang]     │
│ Kelola barang, harga, dan stok minimum                                                    │
├──────────────────────────────────────────────────────────────────────────────────────────┤
│ [Cari kode atau nama barang     ] [Kategori] [Supplier] [Status stok] [Aktif] [Reset]       │
├──────────────────────────────────────────────────────────────────────────────────────────┤
│ Kode     │ Nama Barang      │ Kategori │ Supplier     │ Harga Beli│ Harga Jual│ Stok    │Min│ Status      │ Aksi    │
│─────────┼──────────────────┼──────────┼──────────────┼───────────┼───────────┼─────────┼───┼─────────────┼─────────│
│ AKI-002 │ Aki Kering 5Ah   │ Aki      │ CV Maju Aki  │   210.000 │   265.000 │ 6 unit  │ 2 │ [Aman]       │ Ubah   │
│ BSI-003 │ Busi Standar     │ Sparepart│ Toko Jaya    │    25.000 │    35.000 │ 3 pcs   │ 5 │ [Stok Rendah]│ Ubah   │
│ OLI-001 │ Oli Motor 1L     │ Oli      │ CV Sumber Oli│    50.000 │    65.000 │ 0 botol │ 5 │ [Habis]      │ Ubah   │
│ BAN-014 │ Ban Dalam 17     │ Ban      │ —            │    32.000 │    45.000 │ 10 pcs  │ 3 │ [Aman]       │ Ubah   │
├──────────────────────────────────────────────────────────────────────────────────────────┤
│ Menampilkan 1–20 dari 124 barang  [Sebelumnya] Halaman 1 dari 7 [Berikutnya]  [20] per halaman │
└──────────────────────────────────────────────────────────────────────────────────────────┘
```

### 38.4 Dialog Tambah/Ubah Barang

```text
┌─ Ubah Barang ───────────────────────────────────────┐
│ * wajib diisi                                       │
│ Kode Barang *    [OLI-001          ] (terkunci)     │
│ Nama Barang *    [Oli Motor 1L                    ] │
│ Kategori *       [Oli                           ] │
│ Satuan *         [botol                         ] │
│ Harga Beli *     Rp [                     50.000] │
│ Harga Jual *     Rp [                     65.000] │
│ Stok Minimum *   [  5 ]                          │
│                  Peringatan muncul saat stok ≤ 5    │
│ Stok saat ini    0 botol · Ubah lewat Penyesuaian   │
│ Perubahan harga akan tercatat di riwayat harga.   │
│                               [ Batal ] [ Simpan ]  │
└─────────────────────────────────────────────────────┘
```

### 38.5 Kategori

```text
┌──────────────────────────────────────────────────────────────┐
│ Kategori Barang                          [Tambah Kategori] │
├──────────────────────────────────────────────────────────────┤
│ [Cari kategori        ] [Aktif ]                          │
├──────────────────────────────────────────────────────────────┤
│ Nama Kategori ▲          │ Status       │ Aksi               │
│ Aki                      │ [Aktif]      │ Ubah  Nonaktifkan  │
│ Ban                      │ [Aktif]      │ Ubah  Nonaktifkan  │
│ Oli                      │ [Aktif]      │ Ubah  Nonaktifkan  │
│ Sparepart                │ [Aktif]      │ Ubah  Nonaktifkan  │
├──────────────────────────────────────────────────────────────┤
│ Menampilkan 1–4 dari 4 kategori                              │
└──────────────────────────────────────────────────────────────┘
```

### 38.6 Supplier

```text
┌────────────────────────────────────────────────────────────────────────────┐
│ Supplier                                               [Tambah Supplier] │
├────────────────────────────────────────────────────────────────────────────┤
│ [Cari nama atau telepon  ] [Aktif ]                                     │
├────────────────────────────────────────────────────────────────────────────┤
│ Nama Supplier ▲  │ Telepon       │ Alamat                   │ Status │ Aksi   │
│ CV Maju Aki      │ 0812-xxxx-1122│ Jl. Soekarno-Hatta No…   │[Aktif] │ Ubah · Nonaktifkan │
│ CV Sumber Oli    │ 022-xxx-4455  │ Jl. Kopo No. 12, Band…   │[Aktif] │ Ubah · Nonaktifkan │
│ Toko Jaya        │ 0813-xxxx-7788│ Pasar Ciroyom Blok B…    │[Aktif] │ Ubah · Nonaktifkan │
├────────────────────────────────────────────────────────────────────────────┤
│ Menampilkan 1–3 dari 3 supplier                                            │
└────────────────────────────────────────────────────────────────────────────┘
```

### 38.7 Daftar Pembelian

```text
┌────────────────────────────────────────────────────────────────────────────┐
│ Pembelian                                              [Pembelian Baru]  │
├────────────────────────────────────────────────────────────────────────────┤
│ [Bulan ini ] [Supplier ] [Cari nomor transaksi  ]  [Reset]            │
├────────────────────────────────────────────────────────────────────────────┤
│ No. Transaksi      │ Tanggal (urut)        │ Supplier     │ Barang │ Total     │ Aksi │
│ PB-20261210-000015 │ 10/12/2026 09:58 │ CV Sumber Oli│ 2      │ 1.250.000 │ Lihat│
│ PB-20261203-000014 │ 03/12/2026 10:12 │ Toko Jaya    │ 5      │   980.000 │ Lihat│
├────────────────────────────────────────────────────────────────────────────┤
│ Menampilkan 1–2 dari 14 pembelian        Halaman 1 dari 1        Total periode: Rp 8.450.000 │
└────────────────────────────────────────────────────────────────────────────┘
```

### 38.8 Pembelian Baru (master-detail)

```text
┌──────────────────────────────────────────────────────────────────────────────────────┐
│ Pembelian Baru                                                    ← Kembali ke daftar │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ INFORMASI PEMBELIAN                                                                   │
│ Supplier *  [CV Sumber Oli              ]   Tanggal *  [10/12/2026 ]               │
│ No. Transaksi  Dibuat otomatis setelah disimpan                                       │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ TAMBAH BARANG                                                                         │
│ Barang [OLI-001 — Oli Motor 1L (0 botol) ]  Jumlah [ 20 ]  Harga Beli Rp[ 50.000] │
│                                                               [Tambah ke Daftar]      │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ DAFTAR BARANG                                                                         │
│ No │ Kode    │ Nama Barang    │ Satuan │ Jumlah │ Harga Beli  │ Subtotal    │      │
│ 1  │ OLI-001 │ Oli Motor 1L   │ botol  │   20   │ 50.000 │ 1.000.000   │ Hapus │
│ 2  │ BSI-003 │ Busi Standar   │ pcs    │   10   │ 25.000      │   250.000   │ Hapus │
├──────────────────────────────────────────────────────────────────────────────────────┤
│                                              Jumlah jenis barang          2          │
│                                              TOTAL PEMBELIAN   Rp 1.250.000          │
│                                              (perkiraan, dihitung ulang saat simpan) │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ [ Batal ]                                                    [ Simpan Pembelian ]    │
│                    Cetak nota tidak tersedia pada MVP                                │
└──────────────────────────────────────────────────────────────────────────────────────┘
 Harga terakhir Rp 48.000 · Perubahan akan tercatat di riwayat harga
```

### 38.9 Penjualan Baru (master-detail)

```text
┌──────────────────────────────────────────────────────────────────────────────────────┐
│ Penjualan Baru                                                    ← Kembali ke daftar │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ INFORMASI PENJUALAN                                                                   │
│ Tanggal *  [10/12/2026 11:15 ]        No. Transaksi  Dibuat otomatis                │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ TAMBAH BARANG                                                                         │
│ Barang [BSI-003 — Busi Standar ]  Stok tersedia: 3 pcs                            │
│ Jumlah [  4 ]  Harga Jual Rp [ 35.000]                        [Tambah ke Daftar]      │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ DAFTAR BARANG                                                                         │
│ No │ Kode    │ Nama Barang    │ Stok Tersedia │ Jumlah │ Harga Jual │ Subtotal  │    │
│ 1  │ AKI-002 │ Aki Kering 5Ah │ 6 unit        │   1    │ 265.000    │ 265.000   │ Hapus │
│ 2  │ BSI-003 │ Busi Standar   │ 3 pcs         │   4    │  35.000    │ 140.000   │ Hapus │
│ Stok Busi Standar hanya 3 pcs. Kurangi jumlah untuk melanjutkan.                   │
├──────────────────────────────────────────────────────────────────────────────────────┤
│                                              TOTAL PENJUALAN      Rp 405.000          │
│                                              Estimasi Modal       Rp 310.000          │
│                                              Estimasi Keuntungan  Rp  95.000          │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ [ Batal ]                                                     [ Simpan Penjualan ]     │
│                                              (Simpan tidak aktif: ada stok kurang)   │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

### 38.10 Mutasi Stok

```text
┌──────────────────────────────────────────────────────────────────────────────────────┐
│ Mutasi Stok                                                          [Ekspor CSV]    │
│ Riwayat keluar-masuk setiap barang                                                    │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ [Bulan ini ] [Barang ] [Kategori ] [Jenis ]  [Reset]                              │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ Tanggal (urut)        │ Nama Barang   │ Jenis       │ No. Transaksi      │ Masuk│Keluar│Sebelum│Sesudah│ Oleh │
│ 10/12/2026 11:15 │ Aki Kering 5Ah│ Penjualan   │ PJ-20261210-000042 │      │  −1  │   6   │   5   │ admin│
│ 10/12/2026 09:58 │ Oli Motor 1L  │ Pembelian   │ PB-20261210-000015 │ +20  │      │   0   │  20   │ admin│
│ 09/12/2026 17:02 │ Busi Standar  │ Penyesuaian │ Stok opname rutin  │      │  −1  │   4   │   3   │ admin│
├──────────────────────────────────────────────────────────────────────────────────────┤
│ Menampilkan 1–20 dari 312 mutasi           Halaman 1 dari 16           [20 ]         │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

### 38.11 Penyesuaian Stok

```text
┌──────────────────────────────────────────────────────────┬────────────────────────────────┐
│ Penyesuaian Stok                  [Penyesuaian Baru]   │ PENYESUAIAN BARU               │
│ Samakan stok di aplikasi dengan hitungan fisik di rak    │                                │
├──────────────────────────────────────────────────────────┤ Barang *                       │
│ [Bulan ini ] [Barang ]                                 │ [Busi Standar           ] │
├──────────────────────────────────────────────────────────┤                                │
│ Tanggal (urut)   │ Barang       │ Sistem│ Fisik│ Selisih│ Alasan│ Stok di aplikasi   4 pcs       │
│ 09/12 17:02 │ Busi Standar │   4   │  3   │  −1    │ Stok… │ Stok hasil hitung * [ 3 ]    │
│ 02/12 16:40 │ Ban Dalam 17 │   9   │ 10   │  +1    │ Salah…│ Selisih            −1 (merah)  │
│ 02/12 16:35 │ Oli Motor 1L │   5   │  5   │   0    │ Stok… │ Alasan *                       │
│                                                          │ [Stok opname rutin         ] │
│                                                          │ [Ada 1 busi retak, dibuang   ] │
│                                                          │                                │
│ Menampilkan 1–3 dari 3          1 dari 1                 │        [ Batal ] [ Simpan ]    │
└──────────────────────────────────────────────────────────┴────────────────────────────────┘
```

### 38.12 Laporan

```text
┌──────────────────────────────────────────────────────────────────────────────────────┐
│ Laporan                                                                               │
│ Evaluasi stok dan transaksi per periode                                               │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ [ Stok ] [ Pembelian ] [ Penjualan ] [Keuntungan] [ Perubahan Harga ]               │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ Periode [Bulan ini ] 01/12/2026 – 31/12/2026  [Kategori ] [Barang ]  [Tampilkan]   │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ ┌ Total Penjualan ┐ ┌ Total Modal ┐ ┌ Estimasi Keuntungan ┐                          │
│ │ Rp 11.200.000   │ │ Rp 8.890.000│ │ Rp 2.310.000        │                          │
│ └─────────────────┘ └─────────────┘ └─────────────────────┘                          │
│ Tanggal    │ No. Transaksi      │ Penjualan │ Modal     │ Keuntungan                  │
│ 10/12/2026 │ PJ-20261210-000042 │   270.000 │   205.000 │     65.000                  │
│ 10/12/2026 │ PJ-20261210-000041 │    85.000 │    60.000 │     25.000                  │
├──────────────────────────────────────────────────────────────────────────────────────┤
│ Menampilkan 1–20 dari 63          1 dari 4                           [Ekspor CSV]     │
└──────────────────────────────────────────────────────────────────────────────────────┘
```

### 38.13 Panel Profil dari Kanan

```text
┌────────────────────────────────────┬─────────────────────────────────────────┐
│                                    │ Profil                              [×] │
│                                    │ [Avatar]  admin                         │
│                                    │           Admin                         │
│       Dashboard diredupkan        │ ┌─ Cadangkan & Pulihkan Data ─────────┐ │
│                                    │ │ [Cadangkan Sekarang]                │ │
│                                    │ │ Lima cadangan terakhir (lokal)      │ │
│                                    │ │ Pulihkan Data                       │ │
│                                    │ │ Peringatan · Nama file [          ] │ │
│                                    │ │                     [Pulihkan Data] │ │
│                                    │ └────────────────────────────────────┘ │
│                                    │                [Keluar]                 │
└────────────────────────────────────┴─────────────────────────────────────────┘
```

### 38.14 Notifikasi dan dialog

```text
                                          ┌──────────────────────────────────────┐
                                          │ Penjualan PJ-20261210-000042        │
                                          │   tersimpan · Rp 270.000             │
                                          └──────────────────────────────────────┘

┌─ Penjualan belum tersimpan ─────────────────────────┐
│  Stok Busi Standar tinggal 3 pcs.                   │
│   Jumlah di daftar sudah ditandai. Perbaiki lalu     │
│   simpan kembali.                                    │
│                                         [ Mengerti ] │
└──────────────────────────────────────────────────────┘
```

---

## 39. Checklist Desain Sebelum Implementasi

**Kesesuaian kebutuhan**
- [ ] Setiap halaman memakai endpoint yang ada di PRD bagian 21; bagian bertanda [Menunggu PRD] tidak dibangun.
- [ ] Field turunan `namaSupplierTerakhir` pada respons barang berasal dari pembelian terakhir; bukan kolom database baru.
- [ ] Cetak nota disembunyikan dan stok awal dicatat melalui Penyesuaian Stok sesuai keputusan PRD bagian 30.

**Visual**
- [ ] Warna hanya dari token bagian 4; kontras teks ≥ 4,5 : 1.
- [ ] Status stok tampil sebagai badge pil berlabel teks, tidak hanya warna; ikon boleh mendampingi status.
- [ ] Tipografi dan spacing mengikuti bagian 5–6.
- [ ] Tidak ada ornamen yang tidak mendukung pekerjaan.

**Layout dan navigasi**
- [ ] Halaman memakai `BasePagePanel` (header, filter, isi, footer).
- [ ] Tampilan benar di 1280×720 dan skala 125%.
- [ ] Semua halaman dapat dicapai ≤ 2 klik; menu aktif terlihat jelas.

**Interaksi**
- [ ] Tabel memiliki pencarian, filter, sorting server, pagination, dan empty state.
- [ ] Form transaksi memakai pola master-detail dengan ringkasan total di bawah.
- [ ] Konfirmasi ada untuk semua aksi pada bagian 24.
- [ ] Loading, error, timeout, dan sesi berakhir memiliki tampilan masing-masing.
- [ ] Tombol simpan tidak aktif selama proses (cegah transaksi ganda).
- [ ] Data form tidak hilang saat error.

**Bahasa**
- [ ] Semua label sesuai daftar istilah bagian 37.1; tidak ada istilah teknis atau kode error di layar.
- [ ] Pesan error menjelaskan apa yang terjadi dan apa yang harus dilakukan.

**Aksesibilitas**
- [ ] Semua alur utama bisa dijalankan dengan keyboard saja.
- [ ] Tombol aksi memiliki label yang jelas dan nama aksesibel.
- [ ] Fokus awal dan tombol default dialog sudah ditetapkan.


## 40. Sistem Komponen Visual

| Komponen | Pemakaian |
|---|---|
| `UiColors`, `UiMetrics`, `UiTypography` dan `BengkelLaf` | Warna semantik, ukuran, skala, font sistem, dan default kontrol |
| `GradientBackgroundPanel` | Latar mint diagonal untuk shell dan sisi form login, dengan cache sesuai ukuran |
| `RoundedPanel` dan `SoftShadow` | Permukaan membulat dan bayangan yang di-cache. Nonaktifkan bayangan untuk panel bersarang |
| `SidebarNavButton` | Navigasi berbentuk pil dengan ikon SVG dan fokus keyboard |
| `StatCard` dan `IconBadge` | Statistik pastel yang bisa dinavigasi lewat mouse atau keyboard |
| `SegmentedControl` | Satu pilihan aktif untuk periode |
| `PillButton` | Varian utama, sekunder, bahaya, tautan, aksi sel, dan tombol ikon |
| `TableStyle`, `BadgeCellRenderer`, dan `StockBadgeRenderer` | Tampilan tabel, perataan isi, tooltip, serta badge berlabel |
| `WrappingFlowLayout` | Filter yang pindah baris saat ruang horizontal terbatas |
| `ConfirmDialog`, `Toast`, `LoadingOverlay`, dan `PaginationBar` | Status, konfirmasi, dan navigasi halaman yang konsisten |

Semua komponen visual menggunakan aset lokal dan dependency Swing yang sudah ada. Pengambilan data berjalan lewat kelas API dan `SwingTask`. Pertahankan kontrak endpoint dan alur transaksi yang berlaku.
