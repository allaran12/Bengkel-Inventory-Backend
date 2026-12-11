package com.bengkel.inventory.module.stock.repository;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.module.stock.entity.StockMovement;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;

public final class StockMovementSpecifications {
    private StockMovementSpecifications() { }
    public static Specification<StockMovement> filter(Long productId, Long categoryId, MovementType type,
            LocalDateTime start, LocalDateTime endExclusive) {
        return Specification.allOf(product(productId), category(categoryId), movementType(type), onOrAfter(start), before(endExclusive));
    }
    private static Specification<StockMovement> product(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.get("product").get("id"), id);
    }
    private static Specification<StockMovement> category(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.get("product").get("category").get("id"), id);
    }
    private static Specification<StockMovement> movementType(MovementType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("tipe"), type);
    }
    private static Specification<StockMovement> onOrAfter(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("tanggal"), value);
    }
    private static Specification<StockMovement> before(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.lessThan(root.get("tanggal"), value);
    }
}
