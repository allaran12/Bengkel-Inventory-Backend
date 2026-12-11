package com.bengkel.inventory.module.backup.dto;

import jakarta.validation.constraints.NotBlank;

public record RestoreRequest(@NotBlank(message = "Nama file cadangan wajib diisi") String filename) {}
