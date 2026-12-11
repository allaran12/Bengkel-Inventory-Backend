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

- **Nama tampilan:** "Inventaris Bengkel".
- **Kesan:** rapi, tegas, dan bisa dipercaya, seperti papan kerja bengkel yang tertata.
- **Bentuk:** sudut membulat (8–20 px) pada navigasi dan panel profil, garis tipis abu-abu, bayangan sangat tipis hanya pada dialog dan notifikasi.
- **Ikon:** tidak memakai ikon dekoratif pada menu, tombol, status, maupun form. Logo dan avatar tetap memakai gambar bawaan aplikasi.
- **Logo:** tampilkan hanya `images/logo.png` di tengah bagian atas sidebar, serta gunakan pada kartu login dan panel kiri login; ukuran mengikuti konteks. Jika gagal dibaca, tampilkan inisial "IB" di lingkaran warna primary.
- **Avatar:** gunakan gambar bawaan aplikasi `images/avatar.png` secara bulat. Tidak ada foto per pengguna karena tabel `users` tidak memiliki kolom foto. Jika aset tidak tersedia, tampilkan inisial username.
- **Login:** pertahankan foto inventaris pada panel kiri dengan overlay warna `sidebar-bg` 70%; kartu login berada di tengah panel kanan.
- **Look and Feel:** FlatLaf Light dengan tema kustom `BengkelLaf`.

---

## 4. Warna Utama dan Warna Status

### 4.1 Warna dasar

| Token | Hex | Penggunaan |
|---|---|---|
| `primary` | `#1F4E79` | Tombol utama, tautan, item menu aktif, fokus |
| `primary-hover` | `#183F63` | Hover tombol utama |
| `primary-soft` | `#E5EEF8` | Latar baris terpilih, chip filter aktif |
| `sidebar-bg` | `#16324F` | Latar sidebar |
| `sidebar-text` | `#E6EDF5` | Teks menu sidebar |
| `sidebar-hover` | putih 8% | Latar menu saat hover |
| `sidebar-active` | `#1F4E79` | Latar menu aktif (+ garis kiri putih 3 px) |
| `bg-app` | `#F5F7FA` | Latar area konten |
| `bg-surface` | `#FFFFFF` | Kartu, tabel, form, dialog |
| `border` | `#D9DEE4` | Garis input, kartu, tabel |
| `text-primary` | `#1F2933` | Teks utama |
| `text-secondary` | `#52606D` | Label kecil, keterangan |
| `text-disabled` | `#9AA5B1` | Teks nonaktif |

### 4.2 Warna status

| Status | Teks | Latar | Garis | Penggunaan |
|---|---|---|---|---|
| Berhasil | `#1E6B3A` | `#E3F4E8` | `#9BD3AE` | Notifikasi berhasil, badge "Selesai" |
| Stok Rendah | `#7A5200` | `#FFF3C4` | `#E6B800` | Badge dan kartu stok rendah |
| Habis / Gagal | `#A1271E` | `#FDE4E1` | `#F0A49B` | Badge habis, error, stok tidak cukup |
| Info | `#1F4E79` | `#E5EEF8` | `#A9C4E2` | Pesan informasi |
| Nonaktif | `#52606D` | `#EEF1F4` | `#D9DEE4` | Data nonaktif |
| Tombol bahaya | `#FFFFFF` | `#B42318` | — | Nonaktifkan, Pulihkan Data |

Tint baris tabel: stok rendah `#FFFBEA`, habis `#FFF3F1`. Tint ini hanya pelengkap badge.

Semua pasangan teks/latar di atas memiliki rasio kontras **minimal 4,5 : 1**.

### 4.3 Implementasi Swing (FlatLaf)

```properties
# src/main/resources/com/bengkel/inventory/desktop/theme/BengkelLaf.properties
@accentColor = #1F4E79
@background = #F5F7FA
@foreground = #1F2933
Component.arc = 6
Component.minimumHeight = 36
Button.arc = 6
Button.minimumHeight = 40
TextComponent.arc = 6
TextField.minimumHeight = 40
ComboBox.minimumHeight = 40
Component.focusWidth = 2
Component.focusColor = #1F4E79
Table.rowHeight = 32
Table.showHorizontalLines = true
Table.showVerticalLines = false
Table.gridColor = #E3E8EE
Table.selectionBackground = #DCE8F5
Table.selectionForeground = #1F2933
TableHeader.background = #EEF2F6
TableHeader.height = 34
```

Warna status disimpan di satu class `UiColors` (konstanta `java.awt.Color`), tidak ditulis ulang di setiap panel.

---

## 5. Tipografi

Font: font sistem melalui FlatLaf (`Segoe UI` di Windows, fallback `SansSerif`). Satu keluarga font untuk seluruh aplikasi.

| Gaya | Ukuran | Ketebalan | Penggunaan |
|---|---|---|---|
| Judul halaman | 20 px | Bold | "Data Barang", "Penjualan Baru" |
| Judul bagian | 15 px | Bold | "Daftar Barang", "Barang yang Perlu Dibeli" |
| Teks isi | 13 px | Regular | Label form, isi tabel, isi dialog |
| Teks kecil | 12 px | Regular | Keterangan, tooltip, teks pagination |
| Angka statistik | 26 px | Bold | Nilai di kartu dashboard |
| Angka total transaksi | 22 px | Bold | Total di bagian bawah form transaksi |

Aturan:
- Angka uang dan jumlah **rata kanan**.
- Format uang `Rp 1.250.000`. Desimal hanya ditampilkan jika tidak `,00`.
- Format tanggal `10/12/2026` dan waktu `10/12/2026 09:58`, sesuai AGENT.md.
- Huruf kapital hanya di awal label ("Harga beli terakhir"), bukan Title Case berlebihan atau HURUF BESAR semua.
- Ukuran font mengikuti skala Windows (100%, 125%, 150%) melalui FlatLaf.

---

## 6. Grid dan Spacing

Satuan dasar **8 px**.

| Token | Nilai | Penggunaan |
|---|---|---|
| `xs` | 4 px | Jarak elemen rapat |
| `sm` | 8 px | Jarak antartombol, label–input |
| `md` | 16 px | Jarak antarfield, padding kartu |
| `lg` | 24 px | Padding area konten, jarak antarbagian |
| `xl` | 32 px | Jarak blok besar di dashboard |

| Elemen | Ukuran |
|---|---|
| Tinggi input dan combo box | minimal 40 px |
| Tinggi tombol | minimal 40 px |
| Kartu login | 400 × 500 px, padding 32 px |
| Tinggi item menu sidebar | 46 px |
| Tinggi baris tabel | 44 px |
| Tinggi header tabel | 34 px |
| Lebar label form (kiri) | 140 px |
| Lebar sidebar | 188 px |
| Tinggi topbar | 56 px |

Layout Swing: `BorderLayout` untuk kerangka, `GridBagLayout` untuk form, `FlowLayout`/`BoxLayout` untuk baris tombol dan filter, `CardLayout` untuk pergantian halaman. Spacing memakai `EmptyBorder` dan `Box.createRigidArea`, tidak memakai posisi absolut (`null` layout).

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
│  (188 px)  │ KONTEN (padding 24 px, CardLayout)                    │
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
             [Logo]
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
 Logout
```

- Penjualan diletakkan paling atas di Transaksi karena paling sering dipakai.
- Sidebar memakai panel rounded, lebar 188 px dan teks navigasi 12 px tanpa ikon. Tiap item setinggi 46 px, margin horizontal 12 px, radius 10 px.
- Keadaan semua item seragam: normal transparan dengan teks redup; hover putih transparan 8% dengan teks putih; aktif berlatar `sidebar-active`, teks bold putih, dan indikator putih membulat 3 px di kiri.
- Hover berubah selama 150 ms dengan animasi warna ringan. Fokus keyboard selalu terlihat; navigasi menggunakan satu `ButtonGroup`.
- Judul grup 11 px, kapital, warna `#9FB3C8`, dan jarak atas 20 px; tidak bisa diklik.
- Menu disembunyikan sesuai role. Role Operator (tahap lanjutan) hanya melihat Dashboard, Penjualan, dan Data Barang (lihat saja).
- Tombol teks Logout ada di bagian bawah sidebar dan meminta konfirmasi; versi tidak ditampilkan.
- Pengaturan hanya tersedia pada drawer profil dari kanan dan berisi placeholder "Segera tersedia". Tidak ada menu Pengaturan di sidebar.
- Swing: `JPanel` + `BoxLayout.Y_AXIS`, setiap item adalah `JToggleButton` dalam satu `ButtonGroup`.

---

## 10. Struktur Topbar

```text
┌──────────────────────────────────────────────────────────────────────────┐
│ Data Barang                     Kamis, 10/12/2026   Terhubung   [avatar] Admin     │
│ Kelola barang, harga, dan stok minimum                                     │
└──────────────────────────────────────────────────────────────────────────┘
```

| Elemen | Isi |
|---|---|
| Kiri | Judul halaman (20 px bold) + subjudul satu kalimat (12 px, `text-secondary`) |
| Tengah-kanan | Tanggal hari ini |
| Status koneksi | Label `Terhubung` atau `Tidak terhubung` dengan warna status; tanpa simbol tambahan |
| Profil | Avatar aplikasi bulat, username bold dan role di bawah. Klik chip membuka drawer profil animatif dari kanan. |

Drawer profil menyediakan Pengaturan untuk Admin. Klik di luar drawer, tombol Tutup, atau Escape menyembunyikannya. Logout tersedia sebagai tombol di bawah sidebar.

Avatar profil memakai gambar bawaan aplikasi `images/avatar.png`, bukan foto per pengguna. Username diambil dari sesi login dan role ditampilkan di bawahnya. Jika gambar tidak dapat dimuat, gunakan inisial username.

Logout selalu meminta konfirmasi: "Keluar dari aplikasi? Pastikan transaksi sudah disimpan."

---

## 11. Struktur Dashboard

Data berasal dari `GET /api/dashboard/summary`.

**Baris 1 — Pemilih periode:** combo box `Bulan ini` dengan pilihan Hari ini, 7 hari terakhir, Bulan ini, Bulan lalu, dan Pilih tanggal.

**Baris 2–3 — Kartu statistik (3 kolom × 2 baris):**

| Kartu | Nilai | Warna aksen | Klik |
|---|---|---|---|
| Jenis Barang | `totalJenisBarang` | Biru | Buka Data Barang |
| Stok Rendah | `jumlahStokRendah` | Kuning | Buka Data Barang, filter "Stok Rendah" |
| Stok Habis | `jumlahStokHabis` | Merah | Buka Data Barang, filter "Habis" |
| Total Pembelian | `nilaiPembelian` | Biru | Buka daftar Pembelian, periode sama |
| Total Penjualan | `nilaiPenjualan` | Biru | Buka daftar Penjualan, periode sama |
| Estimasi Keuntungan | `keuntungan` | Hijau | Buka Laporan → Keuntungan |

Kartu Stok Rendah dan Stok Habis bernilai 0 ditampilkan netral (abu-abu) dengan teks "Semua aman".

**Baris 4 — Dua panel berdampingan (60% : 40%):**

1. **Barang yang Perlu Dibeli** (`barangPerluDibeli`, maksimal 10): kolom Kode, Nama Barang, Stok, Min., Status. Tombol baris "Catat Pembelian" membuka form pembelian dengan barang tersebut sudah ditambahkan. Tautan "Lihat semua" → Data Barang filter Stok Rendah.
2. **Transaksi Terbaru** (`transaksiTerbaru`, maksimal 10): Jenis (badge Penjualan/Pembelian), No. Transaksi, Tanggal, Total. Klik dua kali membuka detail.

Label keuntungan selalu ditulis **"Estimasi Keuntungan"** dengan tooltip: "Harga jual dikurangi harga beli terakhir saat barang dijual."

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

---

## 20. Halaman Pengguna dan Pengaturan

Halaman "Pengaturan" dengan tab:

| Tab | Isi | Status |
|---|---|---|
| Akun | Nama pengguna, role, tombol `Keluar` | Tersedia |
| Koneksi Server | Alamat server, batas waktu, tombol `Simpan` (ditulis ke `client.properties`) | Tersedia |
| Cadangkan & Pulihkan Data | Hanya Admin | Tersedia |
| Pengguna | Daftar pengguna, tambah, nonaktifkan | Tidak dibuat pada MVP; endpoint pengelolaan pengguna belum tercantum di PRD. Tab disembunyikan. |
| Ganti Kata Sandi | — | **[Menunggu PRD]** — tidak ada endpoint |

**Cadangkan & Pulihkan Data**
- `Cadangkan Sekarang` → proses → notifikasi berisi nama file, ukuran, dan waktu.
- `Pulihkan Data` (tombol bahaya) → konfirmasi dua langkah, termasuk mengetik kata `PULIHKAN`.
- Daftar file backup dari server tidak ditampilkan pada MVP karena endpoint-nya belum tercantum di PRD. Restore menggunakan field nama file yang tersedia sesuai kontrak endpoint restore.

Pengaturan alamat server juga dapat dibuka dari layar Masuk (tautan "Pengaturan server").

---

## 21. Komponen Tabel

Swing: `JTable` + `AbstractTableModel` per data + renderer kustom.

- Header abu muda, teks 13 px bold, rata sesuai isi kolom.
- Klik header mengurutkan **lewat server** (`sort=kolom,asc|desc`); nama kolom menampilkan keterangan urutan teks. Klik ketiga mengembalikan urutan bawaan.
- Baris selang-seling tidak dipakai; cukup garis horizontal tipis.
- Klik dua kali baris = aksi utama baris (Ubah atau Lihat).
- Kolom Aksi: tombol teks `Ubah` dan menu aksi berbentuk teks. Klik kanan baris membuka menu yang sama.
- Teks panjang dipotong dengan "…" dan tooltip teks lengkap.
- **Pagination (bawah):** `Menampilkan 21–40 dari 124 barang` · `Sebelumnya` · `Halaman 2 dari 7` · `Berikutnya` · `Tampilkan [20] per halaman` (10/20/50/100).
- Seleksi baris tetap tidak hilang saat data dimuat ulang jika barisnya masih ada.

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

| Jenis | Tampilan | Penggunaan | Maksimal per area |
|---|---|---|---|
| Utama | Latar `primary`, teks putih | Simpan, Tambah, Tampilkan | 1 |
| Sekunder | Latar putih, garis `border`, teks `text-primary` | Batal, Reset, Ekspor CSV | Bebas |
| Bahaya | Latar `#B42318`, teks putih | Nonaktifkan (di dialog), Pulihkan Data | 1 |
| Teks | Tanpa latar, teks `primary` | Lihat semua, tautan di tabel | Bebas |

- Label tombol berupa kata kerja yang jelas: `Simpan Penjualan`, bukan `OK`/`Submit`.
- Posisi: tombol utama **selalu paling kanan**, Batal di kirinya.
- Saat proses: tombol nonaktif dan teks berubah, misalnya `Menyimpan…`.
- Tombol default dialog (`getRootPane().setDefaultButton`) = tombol utama, kecuali dialog bahaya (default = Batal).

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

| Badge | Kondisi | Teks |
|---|---|---|---|
| Aman | `stok > stokMinimum` | "Aman" |
| Stok Rendah | `0 < stok <= stokMinimum` | "Stok Rendah" |
| Habis | `stok = 0` | "Habis" |
| Nonaktif | status `INACTIVE` | "Nonaktif" |

- Bentuk: pil, tinggi 22 px, padding 8 px, teks 12 px bold, warna dari bagian 4.2.
- Renderer tabel `StockBadgeRenderer` dipakai di semua tabel yang menampilkan stok.
- Status dihitung dari data server (`lowStock`, `stok`), bukan dihitung ulang dengan aturan berbeda.

---

## 27. Komponen Kartu Statistik

```text
┌──────────────────────────┐
│ Stok Rendah              │  ← label 13 px
│ 9                        │  ← angka 26 px bold
│ barang perlu dibeli      │  ← keterangan 12 px
└──────────────────────────┘
```

- Latar putih, garis `border`, garis aksen kiri 4 px sesuai warna kartu.
- Tinggi 104 px, lebar sepertiga baris.
- Dapat diklik bila memiliki tujuan (kursor tangan + hover latar `#F8FAFC`).
- Nilai uang disingkat hanya jika tidak muat: `Rp 11,2 jt`, dengan nilai lengkap di tooltip.
- Saat memuat, angka diganti teks "…" abu-abu.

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
Sidebar Logout ─  konfirmasi ─  Masuk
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
- Status tidak hanya dengan warna: selalu memiliki label teks; antarmuka tanpa ikon dekoratif.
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
┌───────────────┬──────────────────────────────────────────────────────────────────────────┐
│    [logo]      │ Dashboard                Kamis, 10/12/2026 Terhubung [avatar Admin]     │
│                │ Ringkasan stok dan transaksi                                            │
│───────────────├──────────────────────────────────────────────────────────────────────────┤
│ RINGKASAN     │                                                                          │
│ Dashboard     │                         Segera tersedia                                  │
│ TRANSAKSI     │             Halaman Dashboard tersedia pada tahap fitur.                 │
│ Penjualan     │                                                                          │
│ Pembelian     │                                                                          │
│ STOK          │                                                                          │
│ Mutasi Stok   │                                                                          │
│ Penyesuaian   │                                                                          │
│ DATA MASTER   │                                                                          │
│ Data Barang   │                                                                          │
│ Kategori      │                                                                          │
│ Supplier      │                                                                          │
│ LAPORAN       │                                                                          │
│ Laporan       │                                                                          │
│ Logout        │                                                                          │
└───────────────┴──────────────────────────────────────────────────────────────────────────┘
```

Dashboard pada tahap pondasi menampilkan empty state tanpa ikon. Kartu statistik, tabel stok, dan transaksi terbaru pada bagian 11 menjadi rancangan untuk tahap implementasi Dashboard.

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

### 38.13 Pengaturan

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│ Pengaturan                                                                   │
├──────────────────────────────────────────────────────────────────────────────┤
│ [ Akun ] [ Koneksi Server ] [Cadangkan & Pulihkan Data]                    │
├──────────────────────────────────────────────────────────────────────────────┤
│ CADANGKAN DATA                                                               │
│ Simpan salinan seluruh data. Disarankan setiap hari kerja.                   │
│                                                    [ Cadangkan Sekarang ]    │
│ Cadangan terakhir dari komputer ini                                          │
│ bengkel_inventory_20261210_170501.sql   2,4 MB   10/12/2026 17:05            │
│ bengkel_inventory_20261209_170312.sql   2,4 MB   09/12/2026 17:03            │
│──────────────────────────────────────────────────────────────────────────────│
│ PULIHKAN DATA                                                                │
│ Data saat ini akan diganti dengan isi cadangan. Cadangan pengaman          │
│   dibuat otomatis sebelum proses dimulai.                                    │
│ Nama file cadangan [bengkel_inventory_20261209_170312.sql        ]           │
│                                                         [ Pulihkan Data ]    │
└──────────────────────────────────────────────────────────────────────────────┘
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
- [ ] Status stok tampil sebagai badge berlabel teks, tidak hanya warna dan tanpa ikon.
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
