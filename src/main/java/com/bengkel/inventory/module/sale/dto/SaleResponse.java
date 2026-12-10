package com.bengkel.inventory.module.sale.dto;

import com.bengkel.inventory.common.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleResponse(Long id, String nomorTransaksi, LocalDateTime tanggal, int jumlahBarang,
        BigDecimal total, BigDecimal totalModal, BigDecimal totalKeuntungan, TransactionStatus status) { }
