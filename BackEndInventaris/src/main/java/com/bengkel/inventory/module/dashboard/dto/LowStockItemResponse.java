package com.bengkel.inventory.module.dashboard.dto;

public record LowStockItemResponse(
    Long productId,
    String kodeBarang,
    String namaBarang,
    int stok,
    int stokMinimum,
    String satuan
) {}
