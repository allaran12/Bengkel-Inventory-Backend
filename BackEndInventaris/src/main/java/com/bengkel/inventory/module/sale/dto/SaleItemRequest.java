package com.bengkel.inventory.module.sale.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record SaleItemRequest(@NotNull @Positive Long productId, @NotNull(message = "Jumlah wajib diisi") @Positive(message = "Jumlah harus positif") Integer jumlah,
        @NotNull(message = "Harga wajib diisi") @DecimalMin(value = "0.01", message = "Harga harus positif")
        @Digits(integer = 13, fraction = 2, message = "Maksimal 13 digit dan 2 desimal") BigDecimal hargaJual) { }
