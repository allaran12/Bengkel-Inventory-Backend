package com.bengkel.inventory.module.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseCreateRequest(
        @NotNull @Positive Long supplierId,
        @NotNull(message = "Tanggal wajib diisi") LocalDateTime tanggal,
        @NotEmpty(message = "Minimal satu barang wajib diisi") List<@NotNull(message = "Barang wajib diisi") @Valid PurchaseItemRequest> items,
        @Pattern(regexp = "[a-f0-9]{32}", message = "Referensi transaksi tidak valid") String referensi) {
    public PurchaseCreateRequest(Long supplierId, LocalDateTime tanggal, List<PurchaseItemRequest> items) {
        this(supplierId, tanggal, items, null);
    }
}
