package com.bengkel.inventory.module.supplier.entity;

import com.bengkel.inventory.common.enums.EntityStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_supplier", nullable = false, length = 100)
    private String namaSupplier;

    @Column(name = "nama_unik", length = 100)
    private String namaUnik;

    @Column(length = 255)
    private String alamat;

    @Column(length = 30)
    private String telepon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EntityStatus status = EntityStatus.ACTIVE;

    protected Supplier() {
    }

    public Supplier(String namaSupplier, String alamat, String telepon, EntityStatus status) {
        this.namaSupplier = namaSupplier;
        this.namaUnik = namaSupplier;
        this.alamat = alamat;
        this.telepon = telepon;
        this.status = status;
    }

    public void update(String namaSupplier, String alamat, String telepon, EntityStatus status) {
        if (!this.namaSupplier.equals(namaSupplier)) {
            this.namaSupplier = namaSupplier;
            this.namaUnik = namaSupplier;
        }
        this.alamat = alamat;
        this.telepon = telepon;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getNamaSupplier() { return namaSupplier; }
    public String getAlamat() { return alamat; }
    public String getTelepon() { return telepon; }
    public EntityStatus getStatus() { return status; }
}
