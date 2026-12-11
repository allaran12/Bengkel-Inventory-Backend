package com.bengkel.inventory.module.purchase.service;

import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import com.bengkel.inventory.module.purchase.dto.PurchaseDetailResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseResponse;
import java.time.LocalDate;

public interface PurchaseService {
    PageResponse<PurchaseResponse> findAll(String keyword, Long supplierId, LocalDate startDate,
            LocalDate endDate, int page, int size, String sort);
    PurchaseDetailResponse create(PurchaseCreateRequest request);
    PurchaseDetailResponse findById(Long id);
}
