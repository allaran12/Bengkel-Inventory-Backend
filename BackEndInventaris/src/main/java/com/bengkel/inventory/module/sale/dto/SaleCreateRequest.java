package com.bengkel.inventory.module.sale.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record SaleCreateRequest(
        @NotNull(message = "Tanggal wajib diisi") LocalDateTime tanggal,
        @NotEmpty(message = "Minimal satu barang wajib diisi") List<@NotNull(message = "Barang wajib diisi") @Valid SaleItemRequest> items,
        @Pattern(regexp = "[a-f0-9]{32}", message = "Referensi transaksi tidak valid") String referensi) {
    public SaleCreateRequest(LocalDateTime tanggal, List<SaleItemRequest> items) {
        this(tanggal, items, null);
    }
}
