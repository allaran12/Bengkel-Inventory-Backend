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

    @Query(value = """
            SELECT COUNT(*) FROM products p
            LEFT JOIN (
                SELECT product_id, SUM(stok_sesudah - stok_sebelum) AS balance
                FROM stock_movements GROUP BY product_id
            ) movements ON movements.product_id=p.id
            WHERE p.stok <> COALESCE(movements.balance, 0)
            """, nativeQuery = true)
    long stockDifferences();

    @Query(value = """
            SELECT COUNT(*) FROM sales s WHERE s.status='COMPLETED' AND s.tanggal BETWEEN :start AND :end
            AND NOT EXISTS (
                SELECT d.sale_id FROM sale_details d WHERE d.sale_id=s.id GROUP BY d.sale_id
                HAVING SUM(d.total_modal)=s.total_modal AND SUM(d.keuntungan)=s.total_keuntungan
                   AND SUM(d.subtotal)=s.total
                   AND SUM(d.subtotal<>d.harga_jual*d.jumlah OR d.keuntungan<>d.subtotal-d.total_modal)=0)
            """, nativeQuery = true)
    long saleDifferences(LocalDateTime start, LocalDateTime end);

    @Query(value = """
            SELECT COUNT(*) FROM purchases p WHERE p.status='COMPLETED' AND p.tanggal BETWEEN :start AND :end
            AND NOT EXISTS (
                SELECT d.purchase_id FROM purchase_details d WHERE d.purchase_id=p.id GROUP BY d.purchase_id
                HAVING SUM(d.subtotal)=p.total
                   AND SUM(d.subtotal < (d.harga_beli-0.005)*d.jumlah
                        OR d.subtotal >= (d.harga_beli+0.005)*d.jumlah)=0)
            """, nativeQuery = true)
    long purchaseDifferences(LocalDateTime start, LocalDateTime end);
}
