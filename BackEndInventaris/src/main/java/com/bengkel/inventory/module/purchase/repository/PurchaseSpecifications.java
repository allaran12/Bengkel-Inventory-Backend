package com.bengkel.inventory.module.purchase.repository;

import com.bengkel.inventory.module.purchase.entity.Purchase;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;

public final class PurchaseSpecifications {
    private PurchaseSpecifications() { }

    public static Specification<Purchase> filter(String keyword, Long supplierId,
            LocalDateTime startDate, LocalDateTime endExclusive) {
        return Specification.allOf(keyword(keyword), supplier(supplierId), onOrAfter(startDate), before(endExclusive));
    }

    private static Specification<Purchase> keyword(String keyword) {
        return (root, query, cb) -> keyword == null || keyword.isBlank() ? cb.conjunction()
                : cb.like(cb.lower(root.get("nomorTransaksi")), "%" + keyword.trim().toLowerCase() + "%");
    }
    private static Specification<Purchase> supplier(Long id) {
        return (root, query, cb) -> id == null ? cb.conjunction() : cb.equal(root.get("supplier").get("id"), id);
    }
    private static Specification<Purchase> onOrAfter(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("tanggal"), value);
    }
    private static Specification<Purchase> before(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.lessThan(root.get("tanggal"), value);
    }
}
