package com.bengkel.inventory.module.report.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleReportRow(Long id, String nomorTransaksi, LocalDateTime tanggal,
        int jumlahBarang, BigDecimal total, String status) { }
