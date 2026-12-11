package com.bengkel.inventory.module.product.entity;

import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.util.MoneyUtil;
import com.bengkel.inventory.module.category.entity.Category;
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

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_barang", nullable = false, length = 30)
    private String kodeBarang;

    @Column(name = "nama_barang", nullable = false, length = 100)
    private String namaBarang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = 20)
    private String satuan;

    @Column(name = "harga_beli", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaBeli;

    @Column(name = "harga_jual", nullable = false, precision = 15, scale = 2)
    private BigDecimal hargaJual;

    @Column(nullable = false)
    private int stok;

    @Column(name = "stok_minimum", nullable = false)
    private int stokMinimum;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EntityStatus status = EntityStatus.ACTIVE;

    protected Product() {
    }

    public Product(String kodeBarang, String namaBarang, Category category, String satuan,
            BigDecimal hargaBeli, BigDecimal hargaJual, int stokMinimum) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.category = category;
        this.satuan = satuan;
        this.hargaBeli = MoneyUtil.normalize(hargaBeli);
        this.hargaJual = MoneyUtil.normalize(hargaJual);
        this.stok = 0;
        this.stokMinimum = stokMinimum;
        this.status = EntityStatus.ACTIVE;
    }

    public void update(String namaBarang, Category category, String satuan, BigDecimal hargaBeli,
            BigDecimal hargaJual, int stokMinimum) {
        this.namaBarang = namaBarang;
        this.category = category;
        this.satuan = satuan;
        this.hargaBeli = MoneyUtil.normalize(hargaBeli);
        this.hargaJual = MoneyUtil.normalize(hargaJual);
        this.stokMinimum = stokMinimum;
    }

    public void changeStatus(EntityStatus status) {
        this.status = status;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void updateHargaBeli(BigDecimal hargaBeli) {
        this.hargaBeli = MoneyUtil.normalize(hargaBeli);
    }

    public Long getId() { return id; }
    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public Category getCategory() { return category; }
    public String getSatuan() { return satuan; }
    public BigDecimal getHargaBeli() { return hargaBeli; }
    public BigDecimal getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public EntityStatus getStatus() { return status; }

    public boolean isLowStock() {
        return stok <= stokMinimum;
    }
}
