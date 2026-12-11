package com.bengkel.inventory.module.product.repository;

import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.purchase.entity.PurchaseDetail;
import java.util.List;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsByKodeBarangIgnoreCase(String kodeBarang);

    boolean existsByKodeBarangIgnoreCaseAndIdNot(String kodeBarang, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select d.product.id, p.supplier.namaSupplier
            from PurchaseDetail d join d.purchase p
            where d.product.id in :productIds and p.status = :status
              and not exists (
                select newer.id from PurchaseDetail newer join newer.purchase np
                where newer.product = d.product and np.status = :status
                  and (np.tanggal > p.tanggal or (np.tanggal = p.tanggal and np.id > p.id))
              )
            """)
    List<Object[]> findLatestSuppliers(@Param("productIds") List<Long> productIds,
            @Param("status") TransactionStatus status);
}
