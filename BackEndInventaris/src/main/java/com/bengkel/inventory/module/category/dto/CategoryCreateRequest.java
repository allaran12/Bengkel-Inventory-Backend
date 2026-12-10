package com.bengkel.inventory.module.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryCreateRequest(
        @NotBlank(message = "Nama kategori wajib diisi")
        @Size(max = 100, message = "Nama kategori maksimal 100 karakter")
        String namaKategori) {
}
