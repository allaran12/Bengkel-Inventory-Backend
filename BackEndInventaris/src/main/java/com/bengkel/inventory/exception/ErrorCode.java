package com.bengkel.inventory.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Data tidak valid"),
    INVALID_TRANSACTION(HttpStatus.BAD_REQUEST, "Transaksi tidak valid"),
    INSUFFICIENT_STOCK(HttpStatus.BAD_REQUEST, "Stok tidak mencukupi"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Silakan login terlebih dahulu"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Username atau password salah"),
    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "Terlalu banyak percobaan login. Coba lagi sebentar."),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Gunakan Content-Type application/json"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "Metode HTTP tidak didukung"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Anda tidak memiliki hak akses"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "Data tidak ditemukan"),
    DUPLICATE_DATA(HttpStatus.CONFLICT, "Data sudah ada"),
    CONCURRENT_UPDATE(HttpStatus.CONFLICT, "Data sedang diubah pengguna lain, coba lagi"),
    DATABASE_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "Koneksi database bermasalah"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada server");

    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus status() {
        return status;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
