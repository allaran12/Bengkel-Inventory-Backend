package com.bengkel.inventory.module.category.dto;

import com.bengkel.inventory.common.enums.EntityStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryUpdateRequest(
        @NotBlank(message = "Nama kategori wajib diisi")
        @Size(max = 100, message = "Nama kategori maksimal 100 karakter")
        String namaKategori,
        @NotNull(message = "Status kategori wajib diisi")
        EntityStatus status) {
}
