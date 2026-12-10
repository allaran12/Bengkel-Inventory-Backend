package com.bengkel.inventory.module.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseCreateRequest(
        @NotNull @Positive Long supplierId,
        @NotNull LocalDateTime tanggal,
        @NotEmpty List<@Valid PurchaseItemRequest> items) { }
