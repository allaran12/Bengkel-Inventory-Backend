# Pengujian revisi Inventaris Bengkel

| Pengujian | Hasil |
| --- | --- |
| Backend | 72 tes lulus. Sebanyak 32 dijalankan oleh Maven dengan MySQL pengujian dan 40 tes Testcontainers dijalankan terhadap skema MySQL lokal yang terisolasi karena Docker tidak tersedia. |
| Client Swing | 24 tes lulus. |
| Alur antarmuka | Admin menerima 12 unit dengan total Rp100. Owner menyetujui harga manual Rp15 dan mengaktifkan diskon Rp12,50. Lima unit terjual dengan diskon. Owner menghapus diskon, lalu Admin menjual tujuh unit dengan harga manual. |
| Rekonsiliasi | Dari alur di atas, omzet Rp167,50, modal Rp100, laba kotor Rp67,50, stok nol dan kedua indikator selisih nol. |
| Migrasi | Database contoh versi 2 berhasil naik ke V5. Relasi transaksi lama, biaya penjualan, stok, dan ID supplier tetap terbaca. Supplier lama yang namanya sama bisa diperbarui tanpa mengizinkan duplikat baru. Opsi Terminal untuk membuat Owner juga diuji. |
| Hak akses | Admin dapat membeli dan menjual. Harga baru dari Admin ditahan sampai disetujui Owner. Admin dan Operator ditolak untuk mengubah harga atau memulihkan database. Client menghitung pratinjau dan backend memverifikasi tarif yang berlaku. |
| Transaksi gagal dan paralel | Pengujian mencakup stok tidak cukup, harga tidak cocok, permintaan ganda, batas angka, rollback, dan penjualan bersamaan. |
| Cadangan | Pembuatan cadangan, pemulihan, penolakan skema lama, dan pemulihan dari cadangan pengaman setelah impor gagal telah diuji. |
| Kapasitas | Dashboard, stok, mutasi, dan ekspor CSV diuji dengan 10.000 barang dan 100.000 mutasi. |
| Distribusi | JAR backend dan client dibangun dan dipakai dalam pengujian. Opsi jpackage diuji pada macOS untuk membuat app image. Pembuatan dan pengujian .exe memerlukan Windows. |

Pengujian memakai basis data terisolasi. Perubahan V3 sampai V5 belum diterapkan pada database bengkel yang dipakai sehari-hari.
