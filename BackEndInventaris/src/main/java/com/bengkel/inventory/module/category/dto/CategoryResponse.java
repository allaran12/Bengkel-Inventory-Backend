package com.bengkel.inventory.module.category.dto;

import com.bengkel.inventory.common.enums.EntityStatus;

public record CategoryResponse(Long id, String namaKategori, EntityStatus status) {
}
