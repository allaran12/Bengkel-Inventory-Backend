package com.bengkel.inventory.module.report.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseReportRow(Long id, String nomorTransaksi, LocalDateTime tanggal,
        String namaSupplier, int jumlahBarang, BigDecimal total, String status) { }
