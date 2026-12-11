package com.bengkel.inventory.module.product.repository;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.purchase.entity.Purchase;
import com.bengkel.inventory.module.purchase.entity.PurchaseDetail;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> filter(String keyword, Long categoryId, Long supplierId,
            String stockStatus, EntityStatus status) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) predicates.add(builder.equal(root.get("status"), status));
            if (categoryId != null) predicates.add(builder.equal(root.get("category").get("id"), categoryId));
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(builder.like(builder.lower(root.get("kodeBarang")), pattern),
                        builder.like(builder.lower(root.get("namaBarang")), pattern)));
            }
            if (stockStatus != null) {
                switch (stockStatus) {
                    case "SAFE" -> predicates.add(builder.greaterThan(root.get("stok"), root.get("stokMinimum")));
                    case "LOW" -> predicates.add(builder.and(builder.greaterThan(root.get("stok"), 0),
                            builder.lessThanOrEqualTo(root.get("stok"), root.get("stokMinimum"))));
                    case "OUT" -> predicates.add(builder.equal(root.get("stok"), 0));
                    default -> throw new IllegalArgumentException("Status stok tidak valid");
                }
            }
            if (supplierId != null) {
                Subquery<Long> latestSupplier = query.subquery(Long.class);
                var detail = latestSupplier.from(PurchaseDetail.class);
                Join<PurchaseDetail, Purchase> purchase = detail.join("purchase");
                Subquery<Long> newerPurchase = latestSupplier.subquery(Long.class);
                var newerDetail = newerPurchase.from(PurchaseDetail.class);
                Join<PurchaseDetail, Purchase> newer = newerDetail.join("purchase");
                newerPurchase.select(newer.get("id")).where(
                        builder.equal(newerDetail.get("product"), detail.get("product")),
                        builder.equal(newer.get("status"), TransactionStatus.COMPLETED),
                        builder.or(builder.greaterThan(newer.get("tanggal"), purchase.get("tanggal")),
                                builder.and(builder.equal(newer.get("tanggal"), purchase.get("tanggal")),
                                        builder.greaterThan(newer.get("id"), purchase.get("id")))));
                latestSupplier.select(purchase.get("supplier").get("id")).where(
                        builder.equal(detail.get("product"), root),
                        builder.equal(purchase.get("status"), TransactionStatus.COMPLETED),
                        builder.not(builder.exists(newerPurchase)));
                predicates.add(builder.equal(latestSupplier, supplierId));
            }
            query.distinct(true);
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
