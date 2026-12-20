package com.bengkel.inventory.module.supplier.repository;

import com.bengkel.inventory.module.supplier.entity.Supplier;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SupplierRepository extends JpaRepository<Supplier, Long>, JpaSpecificationExecutor<Supplier> {
    @Query(value = """
            SELECT count(*) FROM suppliers
            WHERE (:exceptId IS NULL OR id <> :exceptId)
              AND TRIM(REGEXP_REPLACE(nama_supplier, '[[:space:]]+', ' ')) COLLATE utf8mb4_unicode_ci = :name
            """, nativeQuery = true)
    long countOtherNames(String name, Long exceptId);

}
