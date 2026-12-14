package com.bengkel.inventory.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Username wajib diisi")
        @Size(max = 50, message = "Username maksimal 50 karakter")
        String username,
        @NotBlank(message = "Password wajib diisi")
        @Size(max = 72, message = "Password maksimal 72 karakter")
        String password) {
    @Override
    public String toString() {
        return "LoginRequest[redacted]";
    }
}
