package com.bengkel.inventory.module.pricehistory.entity;

import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.module.product.entity.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "price_histories")
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipe_harga", nullable = false, length = 10)
    private PriceType tipeHarga;

    @Column(name = "harga_lama", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaLama;

    @Column(name = "harga_baru", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaBaru;

    @Column(name = "sumber_id")
    private Long sumberId;

    @Column(nullable = false)
    private LocalDateTime tanggal;

    protected PriceHistory() {
    }

    public PriceHistory(Product product, PriceType tipeHarga, BigDecimal hargaLama,
            BigDecimal hargaBaru, Long sumberId, LocalDateTime tanggal) {
        this.product = product;
        this.tipeHarga = tipeHarga;
        this.hargaLama = hargaLama;
        this.hargaBaru = hargaBaru;
        this.sumberId = sumberId;
        this.tanggal = tanggal;
    }
}
