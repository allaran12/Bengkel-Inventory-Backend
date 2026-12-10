package com.bengkel.inventory.module.auth.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn, String username, String namaRole) {
}
