package com.bengkel.inventory.module.report.dto;

import java.math.BigDecimal;

public record StockReportRow(Long productId, String kodeBarang, String namaBarang, String namaKategori,
        String satuan, BigDecimal hargaBeli, BigDecimal hargaJual, int stok, int stokMinimum,
        String stockStatus, String status) { }
