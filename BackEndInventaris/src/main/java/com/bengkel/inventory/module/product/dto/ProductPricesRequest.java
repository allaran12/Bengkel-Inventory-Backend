package com.bengkel.inventory.module.product.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ProductPricesRequest(
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal hargaJual,
        @NotNull Boolean diskonAktif,
        @Positive @Digits(integer = 13, fraction = 2) BigDecimal hargaDiskon) { }
