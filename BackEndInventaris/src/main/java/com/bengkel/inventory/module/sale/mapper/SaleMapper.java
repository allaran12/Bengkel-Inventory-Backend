package com.bengkel.inventory.module.sale.mapper;

import com.bengkel.inventory.module.sale.dto.SaleDetailItemResponse;
import com.bengkel.inventory.module.sale.dto.SaleDetailResponse;
import com.bengkel.inventory.module.sale.dto.SaleResponse;
import com.bengkel.inventory.module.sale.entity.Sale;
import org.springframework.stereotype.Component;

@Component
public class SaleMapper {
    public SaleResponse toResponse(Sale sale, int count) {
        return new SaleResponse(sale.getId(), sale.getNomorTransaksi(), sale.getTanggal(), count,
                sale.getTotal(), sale.getTotalModal(), sale.getTotalKeuntungan(), sale.getStatus());
    }
    public SaleDetailResponse toDetailResponse(Sale sale) {
        return new SaleDetailResponse(sale.getId(), sale.getNomorTransaksi(), sale.getTanggal(), sale.getTotal(),
                sale.getTotalModal(), sale.getTotalKeuntungan(), sale.getStatus(), sale.getDetails().stream()
                .map(detail -> new SaleDetailItemResponse(detail.getProduct().getId(),
                        detail.getProduct().getKodeBarang(), detail.getProduct().getNamaBarang(),
                        detail.getProduct().getSatuan(), detail.getJumlah(), detail.getHargaJual(),
                        detail.getHargaModal(), detail.getSubtotal(), detail.getKeuntungan(), detail.getTotalModal())).toList(), sale.getCreatedBy().getUsername());
    }
}
