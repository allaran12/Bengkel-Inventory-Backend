package com.bengkel.inventory.module.stock.service;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.module.product.entity.Product;

public interface StockService {
    Product increase(Long productId, int jumlah, MovementType tipe, Long sumberId, java.math.BigDecimal total);
    Product decrease(Long productId, int jumlah, MovementType tipe, Long sumberId);
    Product adjust(Long productId, int stokFisik, Long sumberId);
}
