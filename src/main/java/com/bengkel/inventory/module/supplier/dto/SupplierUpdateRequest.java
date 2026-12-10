package com.bengkel.inventory.module.supplier.dto;

import com.bengkel.inventory.common.enums.EntityStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SupplierUpdateRequest(
        @NotBlank(message = "Nama supplier wajib diisi")
        @Size(max = 100, message = "Nama supplier maksimal 100 karakter")
        String namaSupplier,
        @Size(max = 255, message = "Alamat maksimal 255 karakter")
        String alamat,
        @Size(max = 30, message = "Telepon maksimal 30 karakter")
        String telepon,
        @NotNull(message = "Status supplier wajib diisi")
        EntityStatus status) {
}
