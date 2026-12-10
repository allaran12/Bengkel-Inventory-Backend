package com.bengkel.inventory.module.sale.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record SaleCreateRequest(@NotNull LocalDateTime tanggal, @NotEmpty List<@Valid SaleItemRequest> items) { }
