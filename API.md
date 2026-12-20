# API Inventaris Bengkel

Alamat lokal bawaan **http://127.0.0.1:8080**. Semua rute di bawah memiliki awalan **/api**. Kirim **Authorization: Bearer TOKEN** setelah login dan **Content-Type: application/json** untuk isi JSON. Masa berlaku token 8 jam. Role Owner memiliki akses Admin dan dua wewenang khusus untuk persetujuan harga dan pemulihan.

## Daftar endpoint

| Metode dan rute setelah /api | Akses | Parameter atau isi request |
| --- | --- | --- |
| POST /**auth/login** | Publik | username, password |
| POST /**auth/logout** | Semua role | Token aktif |
| GET /**dashboard/summary** | Semua role | startDate, endDate |
| GET /**products** | Semua role | keyword, categoryId, supplierId, stockStatus, status, paginasi |
| GET /**products/{id}** | Semua role | ID barang |
| POST /**products** | Owner | Kode dan data barang. Stok awal 0. Alur Swing memakai POST /purchases. |
| PUT /**products/{id}** | Admin, Owner | namaBarang, categoryId, satuan, stokMinimum, hargaBeli dan hargaJual saat ini |
| PUT /**products/{id}/prices** | Owner | hargaJual, diskonAktif, hargaDiskon |
| PATCH /**products/{id}/status** | Admin, Owner | status ACTIVE atau INACTIVE |
| GET /**categories** | Admin, Owner | nama, status, paginasi |
| POST /**categories** | Admin, Owner | namaKategori |
| PUT /**categories/{id}** | Admin, Owner | namaKategori, status |
| GET /**suppliers** | Admin, Owner | keyword, status, paginasi |
| POST /**suppliers** | Admin, Owner | namaSupplier, alamat dan telepon opsional |
| PUT /**suppliers/{id}** | Admin, Owner | namaSupplier, status, alamat dan telepon opsional |
| GET /**purchases** | Admin, Owner | keyword, supplierId, startDate, endDate, paginasi |
| POST /**purchases** | Admin, Owner | supplierId, tanggal, items, referensi opsional |
| GET /**purchases/{id}** | Admin, Owner | ID pembelian |
| GET /**sales** | Semua role | keyword, startDate, endDate, paginasi |
| POST /**sales** | Semua role | tanggal, items, referensi opsional |
| GET /**sales/{id}** | Semua role | ID penjualan |
| GET /**stock-adjustments** | Admin, Owner | productId, startDate, endDate, paginasi |
| POST /**stock-adjustments** | Admin, Owner | productId, stokFisik, alasan, stokSistem opsional |
| GET /**stock-movements** | Admin, Owner | productId, categoryId, tipe, startDate, endDate, format, paginasi |
| GET /**price-histories** | Admin, Owner | productId, categoryId, supplierId, tipe BELI/JUAL, startDate, endDate, format, paginasi |
| GET /**reports/stock** | Admin, Owner | productId, categoryId, supplierId, stockStatus, status, format, paginasi |
| GET /**reports/purchases** | Admin, Owner | Filter laporan transaksi |
| GET /**reports/sales** | Admin, Owner | Filter laporan transaksi |
| GET /**reports/profit** | Admin, Owner | Filter laporan transaksi |
| POST /**backups** | Admin, Owner | Tanpa body |
| POST /**backups/restore** | Owner | filename dari cadangan skema V5 |

Paginasi menggunakan page mulai 0, size maksimal 100 dan sort seperti **tanggal,desc** atau **namaBarang,asc** sesuai kolom endpoint. Rentang tanggal menggunakan **YYYY-MM-DD** dan mencakup hari terakhir. Format transaksi menggunakan tanggal dan jam setempat dalam ISO 8601. Filter laporan transaksi mencakup startDate, endDate, productId, categoryId, supplierId, tipe COMPLETED/CANCELLED, format dan paginasi. Gunakan **format=csv** pada laporan, mutasi, atau riwayat harga untuk mengunduh CSV tanpa paginasi.

Status filter master menerima ACTIVE, INACTIVE, atau ALL. Filter stok menerima SAFE, LOW, atau OUT. ID supplier tetap unik ketika data lama memiliki nama serupa. API mencegah pembuatan nama baru yang berulang setelah normalisasi spasi dan perbandingan nama tanpa membedakan kapitalisasi.

## Pembelian dan harga modal

Kirim pembelian berikut sebagai Admin atau Owner. Pastikan kategori dan supplier aktif. Harga grosir adalah total pada satu baris tagihan supplier. Modal satuan ditampilkan dua desimal dan backend menyimpan total asli.

~~~json
{
  "supplierId": 1,
  "tanggal": "2026-12-20T09:30:00",
  "referensi": "2f84e41154c64ab78f9f5f1d4426ea11",
  "items": [
    {
      "jumlah": 12,
      "hargaGrosir": 100.00,
      "barangBaru": {
        "kodeBarang": "OLI-012-B02",
        "namaBarang": "Oli motor",
        "categoryId": 3,
        "satuan": "botol",
        "hargaBeli": 8.33,
        "hargaJual": 15.00,
        "stokMinimum": 3
      }
    }
  ]
}
~~~

Untuk barcode yang sudah ada, kirim productId sebagai ganti barangBaru. Modal per barang dihitung dari total dibagi jumlah dengan pembulatan HALF_UP. Jika modal satuan berubah, gunakan kode baru. Field hargaBeli di tingkat item masih bisa dipakai klien lama jika hargaGrosir kosong. Jika keduanya terisi, hargaBeli harus cocok dengan hasil pembagian. Pada respons detail pembelian, subtotal menyimpan total baris dan hargaBeli memuat modal per unit yang ditampilkan.

Owner bisa membuat barcode yang langsung disetujui lewat pembelian. Barcode yang dicatat Admin memiliki hargaDisetujui false sampai Owner menyetujui. Penyesuaian stok hanya menerima stok fisik yang sama atau lebih rendah dari saldo. Kirim stokSistem yang terakhir ditampilkan agar aplikasi mendeteksi perubahan saldo sebelum menyimpan.

## Persetujuan, diskon, dan penjualan

Kirim harga berikut ke **PUT /api/products/{id}/prices** sebagai Owner.

~~~json
{
  "hargaJual": 15.00,
  "diskonAktif": true,
  "hargaDiskon": 12.50
}
~~~

Untuk mengakhiri diskon, kirim hargaJual yang sama, diskonAktif false dan hargaDiskon null atau hilangkan hargaDiskon. Harga jual yang berlaku kembali ke 15,00. Respons barang mencakup hargaJual, hargaDiskon dan hargaDisetujui. Transaksi yang sudah disimpan tetap menampilkan harga dan modal saat transaksi.

Contoh **POST /api/sales** dengan diskon aktif.

~~~json
{
  "tanggal": "2026-12-20T09:45:00",
  "referensi": "12ee97ada0b44766bff99c00f6585c35",
  "items": [
    { "productId": 42, "jumlah": 5, "hargaJual": 12.50 }
  ]
}
~~~

Backend mencocokkan hargaJual dengan harga yang sedang berlaku. Jika harga berubah setelah formulir dibuka, muat ulang barang, periksa total dan konfirmasi ulang. Tanggal server menjadi tanggal transaksi. Total modal dari Rp100 untuk 12 unit dapat dialokasikan menjadi Rp41,67 untuk 5 unit dan Rp58,33 untuk 7 unit. Detail penjualan memuat hargaModal per unit yang ditampilkan serta totalModal aktual, subtotal dan keuntungan. Detail penjualan dan pembelian mencantumkan username pencatat.

Referensi opsional berupa 32 karakter heksadesimal kecil. Jika hasil simpan belum jelas karena timeout, periksa daftar transaksi dan gunakan referensi yang sama saat mengulangi formulir. Backend mengembalikan 409 jika referensi sudah digunakan.

## Respons dan kesalahan

Respons JSON sukses memuat timestamp, status, success, message dan data. Pembuatan data memakai HTTP 201. Pengambilan dan pembaruan data memakai HTTP 200. Respons daftar memuat data.content, data.page, data.size, data.totalElements, data.totalPages dan data.sort.

Dashboard memuat periode, jumlah barang dan status stok, nilaiPembelian, nilaiPenjualan, keuntungan, barangPerluDibeli, serta transaksiTerbaru. SelisihStok menghitung jumlah barcode yang saldonya berbeda dari mutasi. SelisihTransaksi menghitung jumlah transaksi dalam periode yang totalnya berbeda dari rincian. Kedua pemeriksaan menggunakan data yang tersimpan di sistem.

Respons kesalahan memuat timestamp, status, code, message dan errors. Contoh akibat jumlah pecahan.

~~~json
{
  "timestamp": "2026-12-20T02:45:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Data tidak valid",
  "errors": []
}
~~~

| HTTP | Arti |
| --- | --- |
| 400 | Format, tanggal, angka, tarif, stok atau aturan transaksi tidak valid |
| 401 | Login salah atau sesi tidak berlaku |
| 403 | Role tidak mempunyai akses |
| 404 | Barang, transaksi, supplier, file, atau rute tidak ditemukan |
| 405 / 415 | Metode atau jenis isi request tidak didukung |
| 409 | Data ganda, perubahan stok serentak, atau pemulihan sedang aktif |
| 429 | Terlalu banyak percobaan login |
| 500 / 503 | Kesalahan internal atau database tidak tersedia |
