package com.bengkel.inventory.module.sale.dto;

import com.bengkel.inventory.common.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleDetailResponse(Long id, String nomorTransaksi, LocalDateTime tanggal, BigDecimal total,
        BigDecimal totalModal, BigDecimal totalKeuntungan, TransactionStatus status,
        List<SaleDetailItemResponse> details, String username) { }
