package com.bengkel.inventory.module.category.repository;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.module.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {

    boolean existsByNamaKategoriIgnoreCase(String namaKategori);

    boolean existsByNamaKategoriIgnoreCaseAndIdNot(String namaKategori, Long id);
}
