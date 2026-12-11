package com.bengkel.inventory.module.report.controller;

import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.report.dto.PriceHistoryReportRow;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class PriceHistoryReportController {
    private final ReportService reports;
    public PriceHistoryReportController(ReportService reports) { this.reports = reports; }

    @GetMapping("/api/price-histories")
    public ResponseEntity<?> priceHistories(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required=false) @Min(1) Long productId, @RequestParam(required=false) @Min(1) Long categoryId,
            @RequestParam(required=false) @Min(1) Long supplierId, @RequestParam(required=false) String tipe,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue="tanggal,desc") String sort,
            @RequestParam(defaultValue="json") String format) {
        if ("csv".equalsIgnoreCase(format)) return ResponseEntity.ok()
                .contentType(new MediaType("text","csv",java.nio.charset.StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"laporan-perubahan-harga.csv\"")
                .body(reports.exportPriceHistories(startDate,endDate,productId,categoryId,supplierId,tipe));
        if (!"json".equalsIgnoreCase(format)) throw new BusinessException(ErrorCode.VALIDATION_ERROR,"Format laporan tidak valid");
        PageResponse<PriceHistoryReportRow> data=reports.priceHistories(startDate,endDate,productId,categoryId,supplierId,tipe,page,size,sort);
        return ResponseEntity.ok(ApiResponse.success("Riwayat harga berhasil diambil",data));
    }
}
