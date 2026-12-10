package com.bengkel.inventory.module.audit.entity;

import com.bengkel.inventory.common.enums.AuditAction;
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
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuditAction aksi;

    @Column(length = 50)
    private String entitas;

    @Column(name = "entitas_id")
    private Long entitasId;

    @Column(nullable = false)
    private LocalDateTime waktu;

    @Column(length = 255)
    private String keterangan;

    protected AuditLog() {
    }

    public AuditLog(User user, AuditAction aksi, String entitas, Long entitasId, LocalDateTime waktu, String keterangan) {
        this.user = user;
        this.aksi = aksi;
        this.entitas = entitas;
        this.entitasId = entitasId;
        this.waktu = waktu;
        this.keterangan = keterangan;
    }
}
