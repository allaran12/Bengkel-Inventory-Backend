package com.bengkel.inventory.module.purchase.dto;

import com.bengkel.inventory.common.enums.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PurchaseResponse(Long id, String nomorTransaksi, LocalDateTime tanggal,
        Long supplierId, String namaSupplier, int jumlahBarang, BigDecimal total,
        TransactionStatus status) { }
