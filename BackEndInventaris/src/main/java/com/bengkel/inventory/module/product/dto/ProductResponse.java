package com.bengkel.inventory.module.product.dto;

import com.bengkel.inventory.common.enums.EntityStatus;
import java.math.BigDecimal;

public record ProductResponse(Long id, String kodeBarang, String namaBarang, Long categoryId,
        String namaKategori, String satuan, BigDecimal hargaBeli, BigDecimal hargaJual,
        int stok, int stokMinimum, boolean lowStock, EntityStatus status, String namaSupplierTerakhir,
        BigDecimal hargaDiskon, boolean hargaDisetujui) {
}
