package com.bengkel.inventory.module.report.controller;

import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.report.dto.ProfitReportRow;
import com.bengkel.inventory.module.report.dto.PurchaseReportRow;
import com.bengkel.inventory.module.report.dto.SaleReportRow;
import com.bengkel.inventory.module.report.dto.StockReportRow;
import com.bengkel.inventory.module.report.service.ReportService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {
    private final ReportService reports;
    public ReportController(ReportService reports) { this.reports = reports; }

    @GetMapping("/stock")
    public ResponseEntity<?> stock(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required=false) @Min(1) Long productId, @RequestParam(required=false) @Min(1) Long categoryId,
            @RequestParam(required=false) @Min(1) Long supplierId, @RequestParam(required=false) String stockStatus,
            @RequestParam(defaultValue="ACTIVE") String status, @RequestParam(defaultValue="0") @Min(0) int page,
            @RequestParam(defaultValue="namaBarang,asc") String sort,
            @RequestParam(defaultValue="20") @Min(1) @Max(100) int size, @RequestParam(defaultValue="json") String format) {
        if (csv(format)) return csv(reports.exportStock(startDate,endDate,productId,categoryId,supplierId,stockStatus,status),"laporan-stok.csv");
        return ok("Laporan stok berhasil diambil",reports.stock(startDate,endDate,productId,categoryId,supplierId,stockStatus,status,page,size,sort));
    }
    @GetMapping("/purchases")
    public ResponseEntity<?> purchases(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required=false) @Min(1) Long productId, @RequestParam(required=false) @Min(1) Long categoryId,
            @RequestParam(required=false) @Min(1) Long supplierId, @RequestParam(required=false) String tipe,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue="tanggal,desc") String sort,
            @RequestParam(defaultValue="json") String format) {
        if (csv(format)) return csv(reports.exportPurchases(startDate,endDate,productId,categoryId,supplierId,tipe),"laporan-pembelian.csv");
        return ok("Laporan pembelian berhasil diambil",reports.purchases(startDate,endDate,productId,categoryId,supplierId,tipe,page,size,sort));
    }
    @GetMapping("/sales")
    public ResponseEntity<?> sales(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required=false) @Min(1) Long productId, @RequestParam(required=false) @Min(1) Long categoryId,
            @RequestParam(required=false) @Min(1) Long supplierId, @RequestParam(required=false) String tipe,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue="tanggal,desc") String sort,
            @RequestParam(defaultValue="json") String format) {
        if (csv(format)) return csv(reports.exportSales(startDate,endDate,productId,categoryId,supplierId,tipe),"laporan-penjualan.csv");
        return ok("Laporan penjualan berhasil diambil",reports.sales(startDate,endDate,productId,categoryId,supplierId,tipe,page,size,sort));
    }
    @GetMapping("/profit")
    public ResponseEntity<?> profit(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required=false) @Min(1) Long productId, @RequestParam(required=false) @Min(1) Long categoryId,
            @RequestParam(required=false) @Min(1) Long supplierId, @RequestParam(required=false) String tipe,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue="tanggal,desc") String sort,
            @RequestParam(defaultValue="json") String format) {
        if (csv(format)) return csv(reports.exportProfit(startDate,endDate,productId,categoryId,supplierId,tipe),"laporan-keuntungan.csv");
        return ok("Laporan keuntungan berhasil diambil",reports.profit(startDate,endDate,productId,categoryId,supplierId,tipe,page,size,sort));
    }
    private boolean csv(String value) { if ("csv".equalsIgnoreCase(value)) return true; if ("json".equalsIgnoreCase(value)) return false; throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Format laporan tidak valid"); }
    private ResponseEntity<String> csv(String content,String filename) { return ResponseEntity.ok().contentType(new MediaType("text","csv",java.nio.charset.StandardCharsets.UTF_8)).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+filename+"\"").body(content); }
    private ResponseEntity<?> ok(String message,Object data) { return ResponseEntity.ok(ApiResponse.success(message,data)); }
}
