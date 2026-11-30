package com.example.secure.opsaudit.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "ops_audit_log")
@Getter
@Setter
@NoArgsConstructor
public class OpsAuditLog extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(nullable = false)
    private String username;

    @Column(name = "role_label", nullable = false)
    private String roleLabel;

    @Column(nullable = false)
    private String event;

    @Column(nullable = false)
    private String entity;

    @Column(nullable = false)
    private String details;

    public OpsAuditLog(String username, String roleLabel, String event, String entity, String details) {
        this.username = username;
        this.roleLabel = roleLabel;
        this.event = event;
        this.entity = entity;
        this.details = details;
    }
}