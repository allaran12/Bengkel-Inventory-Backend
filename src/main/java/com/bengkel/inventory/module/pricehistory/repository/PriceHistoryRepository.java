package com.bengkel.inventory.module.pricehistory.repository;

import com.bengkel.inventory.module.pricehistory.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
}
