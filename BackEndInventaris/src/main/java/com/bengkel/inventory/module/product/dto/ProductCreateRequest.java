package com.bengkel.inventory.module.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductCreateRequest(
        @NotBlank(message = "Kode barang wajib diisi")
        @Size(max = 30, message = "Kode barang maksimal 30 karakter") String kodeBarang,
        @NotBlank(message = "Nama barang wajib diisi")
        @Size(max = 100, message = "Nama barang maksimal 100 karakter") String namaBarang,
        @NotNull(message = "Kategori wajib dipilih") Long categoryId,
        @NotBlank(message = "Satuan wajib diisi")
        @Size(max = 20, message = "Satuan maksimal 20 karakter") String satuan,
        @NotNull(message = "Harga beli wajib diisi") @DecimalMin(value = "0.00", message = "Harga beli tidak boleh negatif")
        @Digits(integer = 13, fraction = 2, message = "Harga beli maksimal 13 digit dan 2 angka desimal") BigDecimal hargaBeli,
        @NotNull(message = "Harga jual wajib diisi") @DecimalMin(value = "0.00", message = "Harga jual tidak boleh negatif")
        @Digits(integer = 13, fraction = 2, message = "Harga jual maksimal 13 digit dan 2 angka desimal") BigDecimal hargaJual,
        @NotNull(message = "Stok minimum wajib diisi") @PositiveOrZero(message = "Stok minimum tidak boleh negatif") Integer stokMinimum) {
}
