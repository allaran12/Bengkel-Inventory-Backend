package com.bengkel.inventory.module.purchase.repository;

import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.purchase.entity.Purchase;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseRepository extends JpaRepository<Purchase, Long>, JpaSpecificationExecutor<Purchase> {
    boolean existsByReferensi(String referensi);

    @Override
    @EntityGraph(attributePaths = "supplier")
    Page<Purchase> findAll(Specification<Purchase> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"supplier", "createdBy", "details", "details.product"})
    Optional<Purchase> findById(Long id);

    @Query("select d.purchase.id, count(d.id) from PurchaseDetail d where d.purchase.id in :ids group by d.purchase.id")
    List<Object[]> countDetailsByPurchaseIds(@Param("ids") List<Long> ids);

    @Query("select p.id, p.nomorTransaksi, p.tanggal, p.total from Purchase p where p.status = :status and p.tanggal >= :startDateTime and p.tanggal <= :endDateTime order by p.tanggal desc")
    List<Object[]> findRecentByStatus(@Param("status") TransactionStatus status, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime, Pageable pageable);
}