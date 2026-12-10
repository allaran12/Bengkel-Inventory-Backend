package com.bengkel.inventory.module.purchase.dto;

import java.math.BigDecimal;

public record PurchaseDetailItemResponse(Long productId, String kodeBarang, String namaBarang,
        String satuan, int jumlah, BigDecimal hargaBeli, BigDecimal subtotal) { }
