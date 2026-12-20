package com.bengkel.inventory.module.purchase.mapper;

import com.bengkel.inventory.module.purchase.dto.PurchaseDetailItemResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseDetailResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseResponse;
import com.bengkel.inventory.module.purchase.entity.Purchase;
import org.springframework.stereotype.Component;

@Component
public class PurchaseMapper {
    public PurchaseResponse toResponse(Purchase purchase, int detailCount) {
        return new PurchaseResponse(purchase.getId(), purchase.getNomorTransaksi(), purchase.getTanggal(),
                purchase.getSupplier().getId(), purchase.getSupplier().getNamaSupplier(), detailCount,
                purchase.getTotal(), purchase.getStatus());
    }

    public PurchaseDetailResponse toDetailResponse(Purchase purchase) {
        return new PurchaseDetailResponse(purchase.getId(), purchase.getNomorTransaksi(), purchase.getTanggal(),
                purchase.getSupplier().getId(), purchase.getSupplier().getNamaSupplier(), purchase.getTotal(),
                purchase.getStatus(), purchase.getDetails().stream().map(detail -> new PurchaseDetailItemResponse(
                        detail.getProduct().getId(), detail.getProduct().getKodeBarang(),
                        detail.getProduct().getNamaBarang(), detail.getProduct().getSatuan(), detail.getJumlah(),
                        detail.getHargaBeli(), detail.getSubtotal())).toList(), purchase.getCreatedBy().getUsername());
    }
}
