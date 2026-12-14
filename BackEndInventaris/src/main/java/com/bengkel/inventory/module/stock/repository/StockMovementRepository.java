package com.bengkel.inventory.module.stock.repository;

import com.bengkel.inventory.module.stock.entity.StockMovement;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long>, JpaSpecificationExecutor<StockMovement> {
    @Override
    @EntityGraph(attributePaths = {"product.category", "createdBy"})
    Page<StockMovement> findAll(Specification<StockMovement> filter, Pageable page);

    @Override
    @EntityGraph(attributePaths = {"product.category", "createdBy"})
    List<StockMovement> findAll(Specification<StockMovement> filter, Sort sort);
}
