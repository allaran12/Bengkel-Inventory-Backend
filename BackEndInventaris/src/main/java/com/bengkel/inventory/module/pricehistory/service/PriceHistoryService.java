package com.bengkel.inventory.module.pricehistory.service;

import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.module.product.entity.Product;
import java.math.BigDecimal;

public interface PriceHistoryService {

    boolean recordIfChanged(Product product, PriceType type, BigDecimal oldPrice, BigDecimal newPrice, Long sourceId);
}
