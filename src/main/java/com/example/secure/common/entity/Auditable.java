package com.example.secure.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class Auditable {

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_date")
    private Instant createdDate;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;

    @Column(name = "user_company_id")
    private String userCompanyId;

    @Column(name = "user_branch_id")
    private String userBranchId;

    @Column(name = "user_building_id")
    private String userBuildingId;

    @Column(name = "enabled")
    private Boolean enabled = true;

    @PrePersist
    protected void auditablePrePersist() {
        Instant now = Instant.now();
        if (createdDate == null) {
            createdDate = now;
        }
        lastModifiedDate = now;
        if (enabled == null) {
            enabled = true;
        }
    }

    @PreUpdate
    protected void auditablePreUpdate() {
        lastModifiedDate = Instant.now();
    }
}
