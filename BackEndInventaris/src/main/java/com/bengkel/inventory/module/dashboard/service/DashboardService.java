package com.bengkel.inventory.module.dashboard.service;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.dashboard.dto.DashboardSummaryResponse;
import com.bengkel.inventory.module.dashboard.dto.LowStockItemResponse;
import com.bengkel.inventory.module.dashboard.dto.RecentTransactionResponse;
import com.bengkel.inventory.module.dashboard.repository.DashboardRepository;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.purchase.repository.PurchaseRepository;
import com.bengkel.inventory.module.sale.repository.SaleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final PurchaseRepository purchaseRepository;
    private final SaleRepository saleRepository;

    public DashboardSummaryResponse getSummary(Optional<LocalDate> startDate, Optional<LocalDate> endDate) {
        YearMonth now = YearMonth.now();
        LocalDate actualStart = startDate.orElseGet(() -> now.atDay(1));
        LocalDate actualEnd = endDate.orElseGet(() -> now.atEndOfMonth());

        if (actualEnd.isBefore(actualStart)) {
            throw new com.bengkel.inventory.exception.BusinessException(
                    com.bengkel.inventory.exception.ErrorCode.VALIDATION_ERROR, "Tanggal akhir mendahului tanggal awal.");
        }
        LocalDateTime startDateTime = actualStart.atStartOfDay();
        LocalDateTime endDateTime = actualEnd.atTime(23, 59, 59);

        int totalJenisBarang = dashboardRepository.countActiveProducts(EntityStatus.ACTIVE);
        int jumlahStokRendah = dashboardRepository.countLowStockProducts(EntityStatus.ACTIVE);
        int jumlahStokHabis = dashboardRepository.countOutOfStockProducts(EntityStatus.ACTIVE);

        BigDecimal nilaiPembelian = dashboardRepository.sumPurchaseValue(TransactionStatus.COMPLETED, startDateTime, endDateTime);
        BigDecimal nilaiPenjualan = dashboardRepository.sumSaleValue(TransactionStatus.COMPLETED, startDateTime, endDateTime);
        BigDecimal keuntungan = dashboardRepository.sumProfit(TransactionStatus.COMPLETED, startDateTime, endDateTime);

        Pageable top10 = PageRequest.of(0, 10);
        List<Product> lowStockItems = dashboardRepository.findLowStockItems(EntityStatus.ACTIVE, top10);
        List<LowStockItemResponse> barangPerluDibeli = lowStockItems.stream()
            .map(p -> new LowStockItemResponse(p.getId(), p.getKodeBarang(), p.getNamaBarang(),
                    p.getStok(), p.getStokMinimum(), p.getSatuan()))
            .toList();

        List<RecentTransactionResponse> transaksiTerbaru = new ArrayList<>();
        
        List<Object[]> purchases = purchaseRepository.findRecentByStatus(TransactionStatus.COMPLETED, startDateTime, endDateTime, top10);
        for (Object[] row : purchases) {
            transaksiTerbaru.add(new RecentTransactionResponse(
                "PEMBELIAN", (String) row[1], (LocalDateTime) row[2], (BigDecimal) row[3]
            ));
        }

        List<Object[]> sales = saleRepository.findRecentByStatus(TransactionStatus.COMPLETED, startDateTime, endDateTime, top10);
        for (Object[] row : sales) {
            transaksiTerbaru.add(new RecentTransactionResponse(
                "PENJUALAN", (String) row[1], (LocalDateTime) row[2], (BigDecimal) row[3]
            ));
        }

        transaksiTerbaru.sort((a, b) -> b.tanggal().compareTo(a.tanggal()));
        if (transaksiTerbaru.size() > 10) {
            transaksiTerbaru.subList(10, transaksiTerbaru.size()).clear();
        }

        return new DashboardSummaryResponse(
            actualStart, actualEnd, totalJenisBarang, jumlahStokRendah, jumlahStokHabis,
            nilaiPembelian, nilaiPenjualan, keuntungan, barangPerluDibeli, transaksiTerbaru,
            dashboardRepository.stockDifferences(),
            dashboardRepository.saleDifferences(startDateTime, endDateTime)
                    + dashboardRepository.purchaseDifferences(startDateTime, endDateTime)
        );
    }
}
