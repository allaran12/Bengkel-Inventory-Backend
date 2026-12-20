package com.bengkel.inventory.module.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardSummaryResponse(
    LocalDate startDate,
    LocalDate endDate,
    int totalJenisBarang,
    int jumlahStokRendah,
    int jumlahStokHabis,
    BigDecimal nilaiPembelian,
    BigDecimal nilaiPenjualan,
    BigDecimal keuntungan,
    List<LowStockItemResponse> barangPerluDibeli,
    List<RecentTransactionResponse> transaksiTerbaru,
    long selisihStok,
    long selisihTransaksi
) {}