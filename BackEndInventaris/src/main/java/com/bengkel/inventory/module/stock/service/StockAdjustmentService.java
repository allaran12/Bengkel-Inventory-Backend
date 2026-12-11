package com.bengkel.inventory.module.stock.service;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentCreateRequest;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentResponse;
import com.bengkel.inventory.module.stock.dto.StockMovementResponse;
import java.time.LocalDate;

public interface StockAdjustmentService {
    StockAdjustmentResponse create(StockAdjustmentCreateRequest request);
    PageResponse<StockAdjustmentResponse> findAdjustments(Long productId, LocalDate startDate, LocalDate endDate,
            int page, int size, String sort);
    PageResponse<StockMovementResponse> findMovements(Long productId, Long categoryId, MovementType type,
            LocalDate startDate, LocalDate endDate, int page, int size, String sort);
    String exportMovements(Long productId, Long categoryId, MovementType type, LocalDate startDate, LocalDate endDate);
}
