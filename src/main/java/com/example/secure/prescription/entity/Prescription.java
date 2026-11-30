package com.example.secure.prescription.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prescription extends Auditable {

    @Id
    private String id;

    @Column(nullable = false)
    private String patient;

    @Column(nullable = false)
    private String doctor;

    @Column(name = "rx_date", nullable = false)
    private LocalDate rxDate;

    @Column(name = "items_count", nullable = false)
    private int itemsCount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String notes;

    @Column(name = "check_identity", nullable = false)
    private boolean checkIdentity;

    @Column(name = "check_legibility", nullable = false)
    private boolean checkLegibility;

    @Column(name = "check_allergy", nullable = false)
    private boolean checkAllergy;

    @Column(name = "check_appropriateness", nullable = false)
    private boolean checkAppropriateness;

    @Column(nullable = false)
    private String medicines;

    public boolean allChecksPassed() {
        return checkIdentity && checkLegibility && checkAllergy && checkAppropriateness;
    }
}