package com.bengkel.inventory.module.stock.mapper;

import com.bengkel.inventory.module.stock.dto.StockAdjustmentResponse;
import com.bengkel.inventory.module.stock.dto.StockMovementResponse;
import com.bengkel.inventory.module.stock.entity.StockAdjustment;
import com.bengkel.inventory.module.stock.entity.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockMapper {
    public StockAdjustmentResponse toResponse(StockAdjustment adjustment) {
        return new StockAdjustmentResponse(adjustment.getId(), adjustment.getTanggal(), adjustment.getProduct().getId(),
                adjustment.getProduct().getKodeBarang(), adjustment.getProduct().getNamaBarang(),
                adjustment.getStokSistem(), adjustment.getStokFisik(), adjustment.getSelisih(), adjustment.getAlasan(),
                adjustment.getCreatedBy().getUsername());
    }
    public StockMovementResponse toResponse(StockMovement movement) {
        boolean incoming = switch (movement.getTipe()) {
            case PURCHASE_IN, ADJUSTMENT_IN, CANCELLATION_IN -> true;
            default -> false;
        };
        return new StockMovementResponse(movement.getId(), movement.getProduct().getId(),
                movement.getProduct().getKodeBarang(), movement.getProduct().getNamaBarang(),
                movement.getProduct().getCategory().getId(), movement.getProduct().getCategory().getNamaKategori(),
                movement.getTipe(), movement.getSumberId(), movement.getTanggal(), movement.getJumlah(),
                incoming ? movement.getJumlah() : 0, incoming ? 0 : movement.getJumlah(),
                movement.getStokSebelum(), movement.getStokSesudah(), movement.getCreatedBy().getUsername());
    }
}
