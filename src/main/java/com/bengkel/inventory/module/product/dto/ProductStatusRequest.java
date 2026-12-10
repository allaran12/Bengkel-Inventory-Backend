package com.bengkel.inventory.module.product.dto;

import com.bengkel.inventory.common.enums.EntityStatus;
import jakarta.validation.constraints.NotNull;

public record ProductStatusRequest(@NotNull(message = "Status barang wajib diisi") EntityStatus status) {
}
