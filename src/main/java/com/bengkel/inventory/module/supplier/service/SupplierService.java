package com.bengkel.inventory.module.supplier.service;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.module.supplier.dto.SupplierCreateRequest;
import com.bengkel.inventory.module.supplier.dto.SupplierResponse;
import com.bengkel.inventory.module.supplier.dto.SupplierUpdateRequest;

public interface SupplierService {

    PageResponse<SupplierResponse> findAll(String keyword, EntityStatus status, int page, int size, String sort);

    SupplierResponse create(SupplierCreateRequest request);

    SupplierResponse update(Long id, SupplierUpdateRequest request);
}
