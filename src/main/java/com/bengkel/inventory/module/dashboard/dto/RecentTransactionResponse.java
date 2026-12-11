package com.bengkel.inventory.module.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecentTransactionResponse(
    String jenis,
    String nomorTransaksi,
    LocalDateTime tanggal,
    BigDecimal total
) {}