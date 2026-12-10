package com.bengkel.inventory.module.sale.service;

import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.sale.dto.SaleCreateRequest;
import com.bengkel.inventory.module.sale.dto.SaleDetailResponse;
import com.bengkel.inventory.module.sale.dto.SaleResponse;
import java.time.LocalDate;

public interface SaleService {
    PageResponse<SaleResponse> findAll(String keyword, LocalDate startDate, LocalDate endDate,
            int page, int size, String sort);
    SaleDetailResponse create(SaleCreateRequest request);
    SaleDetailResponse findById(Long id);
}
