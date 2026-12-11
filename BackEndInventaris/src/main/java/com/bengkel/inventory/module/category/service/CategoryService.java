package com.bengkel.inventory.module.category.service;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.category.dto.CategoryCreateRequest;
import com.bengkel.inventory.module.category.dto.CategoryResponse;
import com.bengkel.inventory.module.category.dto.CategoryUpdateRequest;

public interface CategoryService {

    PageResponse<CategoryResponse> findAll(String nama, EntityStatus status, int page, int size, String sort);

    CategoryResponse create(CategoryCreateRequest request);

    CategoryResponse update(Long id, CategoryUpdateRequest request);
}
