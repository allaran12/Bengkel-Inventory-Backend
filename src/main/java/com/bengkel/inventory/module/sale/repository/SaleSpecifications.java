package com.bengkel.inventory.module.sale.repository;

import com.bengkel.inventory.module.sale.entity.Sale;
import java.time.LocalDateTime;
import org.springframework.data.jpa.domain.Specification;

public final class SaleSpecifications {
    private SaleSpecifications() { }
    public static Specification<Sale> filter(String keyword, LocalDateTime start, LocalDateTime endExclusive) {
        return Specification.allOf(keyword(keyword), onOrAfter(start), before(endExclusive));
    }
    private static Specification<Sale> keyword(String value) {
        return (root, query, cb) -> value == null || value.isBlank() ? cb.conjunction()
                : cb.like(cb.lower(root.get("nomorTransaksi")), "%" + value.trim().toLowerCase() + "%");
    }
    private static Specification<Sale> onOrAfter(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("tanggal"), value);
    }
    private static Specification<Sale> before(LocalDateTime value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.lessThan(root.get("tanggal"), value);
    }
}
