package com.bengkel.inventory.module.stock.dto;

import java.time.LocalDateTime;

public record StockAdjustmentResponse(Long id, LocalDateTime tanggal, Long productId, String kodeBarang,
        String namaBarang, int stokSistem, int stokFisik, int selisih, String alasan, String username) { }
