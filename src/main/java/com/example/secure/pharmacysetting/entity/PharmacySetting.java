package com.example.secure.pharmacysetting.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pharmacy_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PharmacySetting extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 40)
    private String phone;

    @Column(length = 500)
    private String address;

    @Column(nullable = false, length = 40)
    private String currency;

    @Column(name = "low_stock_alerts", nullable = false)
    private Boolean lowStockAlerts;

    @Column(name = "expiry_alerts", nullable = false)
    private Boolean expiryAlerts;

    @Column(name = "rx_verification_required", nullable = false)
    private Boolean rxVerificationRequired;
}
