package com.bengkel.inventory.module.product.service;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.product.dto.ProductCreateRequest;
import com.bengkel.inventory.module.product.dto.ProductResponse;
import com.bengkel.inventory.module.product.dto.ProductPricesRequest;
import com.bengkel.inventory.module.product.dto.ProductUpdateRequest;

public interface ProductService {

    PageResponse<ProductResponse> findAll(String keyword, Long categoryId, Long supplierId,
            String stockStatus, EntityStatus status, int page, int size, String sort);

    ProductResponse create(ProductCreateRequest request);

    ProductResponse findById(Long id);

    ProductResponse approvePrices(Long id, ProductPricesRequest request);

    ProductResponse update(Long id, ProductUpdateRequest request);

    ProductResponse changeStatus(Long id, EntityStatus status);
}
