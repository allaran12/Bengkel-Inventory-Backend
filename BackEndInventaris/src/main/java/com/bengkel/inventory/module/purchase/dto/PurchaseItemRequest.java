package com.bengkel.inventory.module.purchase.dto;

import com.bengkel.inventory.module.product.dto.ProductCreateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PurchaseItemRequest(
        @Positive Long productId,
        @NotNull(message = "Jumlah wajib diisi") @Positive(message = "Jumlah harus positif") Integer jumlah,
        @DecimalMin(value = "0.01", message = "Harga harus positif")
        @Digits(integer = 13, fraction = 2, message = "Maksimal 13 digit dan 2 desimal") BigDecimal hargaBeli,
        @Valid ProductCreateRequest barangBaru,
        @DecimalMin(value = "0.01", message = "Total grosir harus positif")
        @Digits(integer = 13, fraction = 2, message = "Total grosir tidak valid") BigDecimal hargaGrosir) {
    public PurchaseItemRequest(Long productId, Integer jumlah, BigDecimal hargaBeli) {
        this(productId, jumlah, hargaBeli, null, null);
    }
}
