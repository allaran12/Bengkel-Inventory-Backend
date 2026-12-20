package com.bengkel.inventory.module.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StockAdjustmentCreateRequest(
        @NotNull @Min(value = 1, message = "Barang wajib dipilih") Long productId,
        @NotNull @Min(value = 0, message = "Stok fisik tidak boleh negatif") Integer stokFisik,
        @NotBlank(message = "Alasan penyesuaian wajib diisi") @Size(max = 255, message = "Alasan maksimal 255 karakter") String alasan,
        @Min(0) Integer stokSistem) { }
