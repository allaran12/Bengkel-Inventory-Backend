package com.bengkel.inventory.module.sale.entity;

import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.module.user.entity.User;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Entity
@Table(name = "sales")
public class Sale {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "nomor_transaksi", nullable = false, unique = true, length = 25)
    private String nomorTransaksi;
    @Column(length = 32, unique = true, updatable = false)
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    private String referensi;
    @Column(nullable = false)
    private LocalDateTime tanggal;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal total = BigDecimal.ZERO.setScale(2);
    @Column(name = "total_modal", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalModal = BigDecimal.ZERO.setScale(2);
    @Column(name = "total_keuntungan", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalKeuntungan = BigDecimal.ZERO.setScale(2);
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.COMPLETED;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    @OneToMany(mappedBy = "sale", cascade = CascadeType.PERSIST, orphanRemoval = false)
    private List<SaleDetail> details = new ArrayList<>();

    protected Sale() { }

    public Sale(LocalDateTime tanggal, User createdBy, String referensi) {
        this.referensi = referensi;
        this.nomorTransaksi = "PENDING-" + Long.toUnsignedString(ThreadLocalRandom.current().nextLong(), 36);
        this.tanggal = tanggal;
        this.createdBy = createdBy;
        this.status = TransactionStatus.COMPLETED;
    }

    public void addDetail(SaleDetail detail) { details.add(detail); }

    public void recalculateTotals() {
        total = details.stream().map(SaleDetail::getSubtotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        totalModal = details.stream().map(SaleDetail::getTotalModal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        totalKeuntungan = details.stream().map(SaleDetail::getKeuntungan).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public Long getId() { return id; }
    public String getNomorTransaksi() { return nomorTransaksi; }
    public void setNomorTransaksi(String nomorTransaksi) { this.nomorTransaksi = nomorTransaksi; }
    public LocalDateTime getTanggal() { return tanggal; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getTotalModal() { return totalModal; }
    public BigDecimal getTotalKeuntungan() { return totalKeuntungan; }
    public TransactionStatus getStatus() { return status; }
    public User getCreatedBy() { return createdBy; }
    public List<SaleDetail> getDetails() { return List.copyOf(details); }
}
