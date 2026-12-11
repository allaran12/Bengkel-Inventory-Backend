package com.bengkel.inventory.module.report.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceHistoryReportRow(Long id, Long productId, String kodeBarang, String namaBarang,
        String tipeHarga, BigDecimal hargaLama, BigDecimal hargaBaru, LocalDateTime tanggal,
        String nomorTransaksi, String namaSupplier, String username) { }
