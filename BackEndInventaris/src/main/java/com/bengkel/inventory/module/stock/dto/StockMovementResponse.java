package com.bengkel.inventory.module.stock.dto;

import com.bengkel.inventory.common.enums.MovementType;
import java.time.LocalDateTime;

public record StockMovementResponse(Long id, Long productId, String kodeBarang, String namaBarang,
        Long categoryId, String namaKategori, MovementType tipe, Long sumberId, LocalDateTime tanggal,
        int jumlah, int masuk, int keluar, int stokSebelum, int stokSesudah, String username) { }
