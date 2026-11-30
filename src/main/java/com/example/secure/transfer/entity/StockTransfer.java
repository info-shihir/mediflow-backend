package com.example.secure.transfer.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "stock_transfers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockTransfer extends Auditable {

    @Id
    private String id;

    @Column(nullable = false)
    private String medicine;

    @Column(name = "from_branch", nullable = false)
    private String fromBranch;

    @Column(name = "to_branch", nullable = false)
    private String toBranch;

    @Column(nullable = false)
    private int qty;

    @Column(nullable = false)
    private String status;

    @Column(name = "batch_id", nullable = false)
    private long batchId;

    private String notes;

    @Version
    @Column(nullable = false)
    private long version;
}