package com.bengkel.inventory.module.supplier.dto;

import com.bengkel.inventory.common.enums.EntityStatus;

public record SupplierResponse(Long id, String namaSupplier, String alamat, String telepon, EntityStatus status) {
}
