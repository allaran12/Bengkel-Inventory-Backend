package com.bengkel.inventory.module.category.entity;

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
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_kategori", nullable = false, length = 100)
    private String namaKategori;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EntityStatus status = EntityStatus.ACTIVE;

    protected Category() {
    }

    public Category(String namaKategori, EntityStatus status) {
        this.namaKategori = namaKategori;
        this.status = status;
    }

    public void update(String namaKategori, EntityStatus status) {
        this.namaKategori = namaKategori;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public EntityStatus getStatus() {
        return status;
    }
}
