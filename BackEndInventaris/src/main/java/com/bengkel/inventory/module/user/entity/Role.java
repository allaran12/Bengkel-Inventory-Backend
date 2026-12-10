package com.bengkel.inventory.module.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_role", nullable = false, unique = true, length = 20)
    private String namaRole;

    protected Role() {
    }

    public Long getId() {
        return id;
    }

    public String getNamaRole() {
        return namaRole;
    }
}
