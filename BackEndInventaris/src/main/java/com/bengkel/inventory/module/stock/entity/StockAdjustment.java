package com.bengkel.inventory.module.stock.entity;

import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_adjustments")
public class StockAdjustment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(name = "stok_sistem", nullable = false) private int stokSistem;
    @Column(name = "stok_fisik", nullable = false) private int stokFisik;
    @Column(nullable = false) private int selisih;
    @Column(nullable = false, length = 255) private String alasan;
    @Column(nullable = false) private LocalDateTime tanggal;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    protected StockAdjustment() { }
    public StockAdjustment(Product product, int stokSistem, int stokFisik, int selisih, String alasan,
            LocalDateTime tanggal, User createdBy) {
        this.product = product; this.stokSistem = stokSistem; this.stokFisik = stokFisik;
        this.selisih = selisih; this.alasan = alasan; this.tanggal = tanggal; this.createdBy = createdBy;
    }
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public int getStokSistem() { return stokSistem; }
    public int getStokFisik() { return stokFisik; }
    public int getSelisih() { return selisih; }
    public String getAlasan() { return alasan; }
    public LocalDateTime getTanggal() { return tanggal; }
    public User getCreatedBy() { return createdBy; }
}
