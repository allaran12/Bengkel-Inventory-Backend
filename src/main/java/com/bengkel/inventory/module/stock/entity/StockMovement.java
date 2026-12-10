package com.bengkel.inventory.module.stock.entity;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.user.entity.User;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
public class StockMovement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private MovementType tipe;
    @Column(name = "sumber_id")
    private Long sumberId;
    @Column(nullable = false)
    private int jumlah;
    @Column(name = "stok_sebelum", nullable = false)
    private int stokSebelum;
    @Column(name = "stok_sesudah", nullable = false)
    private int stokSesudah;
    @Column(nullable = false)
    private LocalDateTime tanggal;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    protected StockMovement() { }
    public StockMovement(Product product, MovementType tipe, Long sumberId, int jumlah,
            int stokSebelum, int stokSesudah, LocalDateTime tanggal, User createdBy) {
        this.product = product; this.tipe = tipe; this.sumberId = sumberId; this.jumlah = jumlah;
        this.stokSebelum = stokSebelum; this.stokSesudah = stokSesudah; this.tanggal = tanggal; this.createdBy = createdBy;
    }
    public Long getId() { return id; }
    public Product getProduct() { return product; }
    public MovementType getTipe() { return tipe; }
    public Long getSumberId() { return sumberId; }
    public int getJumlah() { return jumlah; }
    public int getStokSebelum() { return stokSebelum; }
    public int getStokSesudah() { return stokSesudah; }
    public LocalDateTime getTanggal() { return tanggal; }
    public User getCreatedBy() { return createdBy; }
}
