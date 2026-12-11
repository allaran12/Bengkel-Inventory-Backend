package com.bengkel.inventory.module.dashboard.repository;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.product.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DashboardRepository extends JpaRepository<Product, Long> {

    @Query("select count(p) from Product p where p.status = :status")
    int countActiveProducts(@Param("status") EntityStatus status);

    @Query("select count(p) from Product p where p.status = :status and p.stok <= p.stokMinimum")
    int countLowStockProducts(@Param("status") EntityStatus status);

    @Query("select count(p) from Product p where p.status = :status and p.stok = 0")
    int countOutOfStockProducts(@Param("status") EntityStatus status);

    @Query("select coalesce(sum(p.total), 0) from Purchase p where p.status = :status and p.tanggal >= :startDateTime and p.tanggal <= :endDateTime")
    BigDecimal sumPurchaseValue(@Param("status") TransactionStatus status, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    @Query("select coalesce(sum(s.total), 0) from Sale s where s.status = :status and s.tanggal >= :startDateTime and s.tanggal <= :endDateTime")
    BigDecimal sumSaleValue(@Param("status") TransactionStatus status, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    @Query("select coalesce(sum(s.totalKeuntungan), 0) from Sale s where s.status = :status and s.tanggal >= :startDateTime and s.tanggal <= :endDateTime")
    BigDecimal sumProfit(@Param("status") TransactionStatus status, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    @Query("select p from Product p where p.status = :status and p.stok <= p.stokMinimum order by p.stok asc")
    List<Product> findLowStockItems(@Param("status") EntityStatus status, Pageable pageable);
}