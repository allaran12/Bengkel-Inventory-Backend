package com.bengkel.inventory.module.supplier.mapper;

import com.bengkel.inventory.module.supplier.dto.SupplierResponse;
import com.bengkel.inventory.module.supplier.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper {

    public SupplierResponse toResponse(Supplier supplier) {
        return new SupplierResponse(supplier.getId(), supplier.getNamaSupplier(), supplier.getAlamat(),
                supplier.getTelepon(), supplier.getStatus());
    }
}
