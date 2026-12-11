package com.bengkel.inventory.module.report.service;

import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.report.dto.PriceHistoryReportRow;
import com.bengkel.inventory.module.report.dto.ProfitReportRow;
import com.bengkel.inventory.module.report.dto.PurchaseReportRow;
import com.bengkel.inventory.module.report.dto.SaleReportRow;
import com.bengkel.inventory.module.report.dto.StockReportRow;
import java.time.LocalDate;

public interface ReportService {
    PageResponse<StockReportRow> stock(LocalDate startDate, LocalDate endDate, Long productId, Long categoryId,
            Long supplierId, String stockStatus, String status, int page, int size, String sort);
    PageResponse<PurchaseReportRow> purchases(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe, int page, int size, String sort);
    PageResponse<SaleReportRow> sales(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe, int page, int size, String sort);
    PageResponse<ProfitReportRow> profit(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe, int page, int size, String sort);
    PageResponse<PriceHistoryReportRow> priceHistories(LocalDate startDate, LocalDate endDate,
            Long productId, Long categoryId, Long supplierId, String tipe, int page, int size, String sort);
    String exportStock(LocalDate startDate, LocalDate endDate, Long productId, Long categoryId,
            Long supplierId, String stockStatus, String status);
    String exportPurchases(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe);
    String exportSales(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe);
    String exportProfit(LocalDate startDate, LocalDate endDate, Long productId,
            Long categoryId, Long supplierId, String tipe);
    String exportPriceHistories(LocalDate startDate, LocalDate endDate,
            Long productId, Long categoryId, Long supplierId, String tipe);
}
