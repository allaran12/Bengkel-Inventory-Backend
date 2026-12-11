package com.bengkel.inventory.module.category.mapper;

import com.bengkel.inventory.module.category.dto.CategoryResponse;
import com.bengkel.inventory.module.category.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getNamaKategori(), category.getStatus());
    }
}
