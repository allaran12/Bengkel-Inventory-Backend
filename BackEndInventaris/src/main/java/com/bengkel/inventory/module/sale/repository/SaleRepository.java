package com.bengkel.inventory.module.sale.repository;

import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.sale.entity.Sale;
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

public interface SaleRepository extends JpaRepository<Sale, Long>, JpaSpecificationExecutor<Sale> {
    boolean existsByReferensi(String referensi);

    @Override Page<Sale> findAll(Specification<Sale> specification, Pageable pageable);
    @Override @EntityGraph(attributePaths = {"createdBy", "details", "details.product"})
    Optional<Sale> findById(Long id);

    @Query("select d.sale.id, count(d.id) from SaleDetail d where d.sale.id in :ids group by d.sale.id")
    List<Object[]> countDetailsBySaleIds(@Param("ids") List<Long> ids);

    @Query("select s.id, s.nomorTransaksi, s.tanggal, s.total from Sale s where s.status = :status and s.tanggal >= :startDateTime and s.tanggal <= :endDateTime order by s.tanggal desc")
    List<Object[]> findRecentByStatus(@Param("status") TransactionStatus status, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime, Pageable pageable);
}