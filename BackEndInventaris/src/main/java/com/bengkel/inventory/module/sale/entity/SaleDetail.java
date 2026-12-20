package com.bengkel.inventory.module.sale.entity;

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
@Table(name = "sale_details")
public class SaleDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(nullable = false)
    private int jumlah;
    @Column(name = "harga_jual", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaJual;
    @Column(name = "harga_modal", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaModal;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal keuntungan;
    @Column(name = "total_modal", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalModal;

    protected SaleDetail() { }
    public SaleDetail(Sale sale, Product product, int jumlah, BigDecimal hargaJual,
            BigDecimal hargaModal, BigDecimal subtotal, BigDecimal keuntungan) {
        this.sale = sale; this.product = product; this.jumlah = jumlah; this.hargaJual = hargaJual;
        this.hargaModal = hargaModal; this.subtotal = subtotal; this.keuntungan = keuntungan;
        this.totalModal = subtotal.subtract(keuntungan);
    }
    public Long getId() { return id; }
    public Sale getSale() { return sale; }
    public Product getProduct() { return product; }
    public int getJumlah() { return jumlah; }
    public BigDecimal getHargaJual() { return hargaJual; }
    public BigDecimal getHargaModal() { return hargaModal; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getKeuntungan() { return keuntungan; }
    public BigDecimal getTotalModal() { return totalModal; }
}
