package com.bengkel.inventory.module.purchase.dto;

import com.bengkel.inventory.common.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseDetailResponse(Long id, String nomorTransaksi, LocalDateTime tanggal,
        Long supplierId, String namaSupplier, BigDecimal total, TransactionStatus status,
        List<PurchaseDetailItemResponse> details, String username) { }
