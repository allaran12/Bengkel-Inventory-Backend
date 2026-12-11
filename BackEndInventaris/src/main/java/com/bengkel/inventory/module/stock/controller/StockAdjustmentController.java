package com.bengkel.inventory.module.stock.controller;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentCreateRequest;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentResponse;
import com.bengkel.inventory.module.stock.dto.StockMovementResponse;
import com.bengkel.inventory.module.stock.service.StockAdjustmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class StockAdjustmentController {
    private final StockAdjustmentService service;
    public StockAdjustmentController(StockAdjustmentService service) { this.service = service; }

    @PostMapping("/api/stock-adjustments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StockAdjustmentResponse>> create(@Valid @RequestBody StockAdjustmentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Penyesuaian stok berhasil disimpan", service.create(request)));
    }

    @GetMapping("/api/stock-adjustments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<StockAdjustmentResponse>>> findAdjustments(
            @RequestParam(required = false) @Min(1) Long productId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "tanggal,desc") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Data penyesuaian stok berhasil diambil",
                service.findAdjustments(productId, startDate, endDate, page, size, sort)));
    }

    @GetMapping("/api/stock-movements")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findMovements(
            @RequestParam(required = false) @Min(1) Long productId,
            @RequestParam(required = false) @Min(1) Long categoryId,
            @RequestParam(name = "tipe", required = false) MovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "tanggal,desc") String sort, @RequestParam(defaultValue = "json") String format) {
        if ("csv".equalsIgnoreCase(format)) return ResponseEntity.ok().contentType(new MediaType("text","csv",java.nio.charset.StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"laporan-mutasi-stok.csv\"")
                .body(service.exportMovements(productId,categoryId,type,startDate,endDate));
        if (!"json".equalsIgnoreCase(format)) throw new com.bengkel.inventory.exception.BusinessException(
                com.bengkel.inventory.exception.ErrorCode.VALIDATION_ERROR,"Format laporan tidak valid");
        return ResponseEntity.ok(ApiResponse.success("Data mutasi stok berhasil diambil",
                service.findMovements(productId, categoryId, type, startDate, endDate, page, size, sort)));
    }
}
