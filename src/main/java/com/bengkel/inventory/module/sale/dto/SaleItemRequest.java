package com.bengkel.inventory.module.sale.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record SaleItemRequest(@NotNull @Positive Long productId, @NotNull @Positive Integer jumlah,
        @NotNull @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal hargaJual) { }
