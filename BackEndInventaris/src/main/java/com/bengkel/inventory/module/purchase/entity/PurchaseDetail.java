package com.bengkel.inventory.module.purchase.entity;

import com.bengkel.inventory.module.product.entity.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "purchase_details")
public class PurchaseDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "purchase_id", nullable = false)
    private Purchase purchase;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false)
    private int jumlah;
    @Column(name = "harga_beli", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaBeli;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    protected PurchaseDetail() { }
    public PurchaseDetail(Purchase purchase, Product product, int jumlah, BigDecimal hargaBeli, BigDecimal subtotal) {
        this.purchase = purchase;
        this.product = product;
        this.jumlah = jumlah;
        this.hargaBeli = hargaBeli;
        this.subtotal = subtotal;
    }
    public Long getId() { return id; }
    public Purchase getPurchase() { return purchase; }
    public Product getProduct() { return product; }
    public int getJumlah() { return jumlah; }
    public BigDecimal getHargaBeli() { return hargaBeli; }
    public BigDecimal getSubtotal() { return subtotal; }
}
