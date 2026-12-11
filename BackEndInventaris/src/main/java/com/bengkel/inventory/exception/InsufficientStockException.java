package com.bengkel.inventory.exception;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String message) {
        super(ErrorCode.INSUFFICIENT_STOCK, message);
    }

    public InsufficientStockException(String namaBarang, int tersedia, int diminta) {
        this("Stok " + namaBarang + " tidak mencukupi. Tersedia " + tersedia + ", diminta " + diminta);
    }
}
