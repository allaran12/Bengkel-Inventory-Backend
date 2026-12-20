package com.bengkel.inventory.module.sale.dto;

import java.math.BigDecimal;

public record SaleDetailItemResponse(Long productId, String kodeBarang, String namaBarang, String satuan,
        int jumlah, BigDecimal hargaJual, BigDecimal hargaModal, BigDecimal subtotal, BigDecimal keuntungan, BigDecimal totalModal) { }
