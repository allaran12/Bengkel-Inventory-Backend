package com.bengkel.inventory.module.stock.repository;

import com.bengkel.inventory.module.stock.entity.StockAdjustment;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;

public final class StockAdjustmentSpecifications {
    private StockAdjustmentSpecifications() { }
    public static Specification<StockAdjustment> filter(Long productId, LocalDateTime start, LocalDateTime endExclusive) {
        return Specification.allOf(product(productId), onOrAfter(start), before(endExclusive));
    }
    private static Specification<StockAdjustment> product(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.get("product").get("id"), id);
    }
    private static Specification<StockAdjustment> onOrAfter(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("tanggal"), value);
    }
    private static Specification<StockAdjustment> before(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.lessThan(root.get("tanggal"), value);
    }
}
