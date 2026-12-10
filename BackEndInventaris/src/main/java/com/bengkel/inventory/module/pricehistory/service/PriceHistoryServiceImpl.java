package com.bengkel.inventory.module.pricehistory.service;

import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.module.pricehistory.entity.PriceHistory;
import com.bengkel.inventory.module.pricehistory.repository.PriceHistoryRepository;
import com.bengkel.inventory.module.product.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class PriceHistoryServiceImpl implements PriceHistoryService {

    private final PriceHistoryRepository priceHistoryRepository;

    public PriceHistoryServiceImpl(PriceHistoryRepository priceHistoryRepository) {
        this.priceHistoryRepository = priceHistoryRepository;
    }

    @Override
    public boolean recordIfChanged(Product product, PriceType type, BigDecimal oldPrice,
            BigDecimal newPrice, Long sourceId) {
        if (oldPrice.compareTo(newPrice) == 0) return false;
        priceHistoryRepository.save(new PriceHistory(product, type, oldPrice, newPrice, sourceId, LocalDateTime.now()));
        return true;
    }
}
