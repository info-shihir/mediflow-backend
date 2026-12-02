package com.example.secure.pos.hold.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pos_stock_holds")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosStockHold extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hold_token", nullable = false)
    private UUID holdToken;

    @Column(name = "batch_id", nullable = false)
    private Long batchId;

    @Column(nullable = false)
    private Integer qty;

    @Column(nullable = false, length = 100)
    private String branch;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}
