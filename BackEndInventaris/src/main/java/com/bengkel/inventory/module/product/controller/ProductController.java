package com.bengkel.inventory.module.product.controller;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.product.dto.ProductCreateRequest;
import com.bengkel.inventory.module.product.dto.ProductResponse;
import com.bengkel.inventory.module.product.dto.ProductPricesRequest;
import com.bengkel.inventory.module.product.dto.ProductStatusRequest;
import com.bengkel.inventory.module.product.dto.ProductUpdateRequest;
import com.bengkel.inventory.module.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @Min(1) Long categoryId,
            @RequestParam(required = false) @Min(1) Long supplierId,
            @RequestParam(required = false) String stockStatus,
            @RequestParam(defaultValue = "ACTIVE") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "namaBarang,asc") String sort) {
        return ResponseEntity.ok(ApiResponse.success("Data barang berhasil diambil", productService.findAll(
                keyword, categoryId, supplierId, parseStockStatus(stockStatus), parseStatus(status), page, size, sort)));
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Barang berhasil ditambahkan", productService.create(request)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ProductResponse>> findById(@PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(ApiResponse.success("Detail barang berhasil diambil", productService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable @Min(1) Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Barang berhasil diperbarui", productService.update(id, request)));
    }

    @PutMapping("/{id}/prices")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<ProductResponse>> approvePrices(@PathVariable @Min(1) Long id,
            @Valid @RequestBody ProductPricesRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Harga disetujui", productService.approvePrices(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> changeStatus(@PathVariable @Min(1) Long id,
            @Valid @RequestBody ProductStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Status barang berhasil diperbarui",
                productService.changeStatus(id, request.status())));
    }

    private EntityStatus parseStatus(String value) {
        if ("ALL".equalsIgnoreCase(value)) return null;
        try {
            return EntityStatus.valueOf(value.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Status barang tidak valid");
        }
    }

    private String parseStockStatus(String value) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.toUpperCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("SAFE", "LOW", "OUT").contains(normalized)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Status stok tidak valid");
        }
        return normalized;
    }
}
