package com.bengkel.inventory.module.purchase.controller;

import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import com.bengkel.inventory.module.purchase.dto.PurchaseDetailResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseResponse;
import com.bengkel.inventory.module.purchase.service.PurchaseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    private final PurchaseService purchaseService;
    public PurchaseController(PurchaseService purchaseService) { this.purchaseService = purchaseService; }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<PurchaseResponse>>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @Min(1) Long supplierId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "tanggal,desc") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Data pembelian berhasil diambil",
                purchaseService.findAll(keyword, supplierId, startDate, endDate, page, size, sort)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PurchaseDetailResponse>> create(@Valid @RequestBody PurchaseCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Pembelian berhasil disimpan", purchaseService.create(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PurchaseDetailResponse>> findById(@PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(ApiResponse.success("Detail pembelian berhasil diambil", purchaseService.findById(id)));
    }
}
