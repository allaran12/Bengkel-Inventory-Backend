package com.bengkel.inventory.module.report.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProfitReportRow(Long id, String nomorTransaksi, LocalDateTime tanggal,
        BigDecimal total, BigDecimal totalModal, BigDecimal totalKeuntungan) { }
