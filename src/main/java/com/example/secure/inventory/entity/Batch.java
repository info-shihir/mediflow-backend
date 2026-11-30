package com.example.secure.inventory.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "batches")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Batch extends Auditable {

    @Id
    private Long id;

    @Column(nullable = false)
    private String medicine;

    @Column(nullable = false)
    private String generic;

    @Column(nullable = false)
    private String sku;

    @Column(nullable = false)
    private String barcode;

    @Column(name = "batch_no", nullable = false)
    private String batchNo;

    @Column(nullable = false)
    private String branch;

    @Column(nullable = false)
    private LocalDate expiry;

    @Column(nullable = false)
    private int stock;

    @Column(name = "reorder_point", nullable = false)
    private int reorderPoint;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private BigDecimal cost;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String supplier;

    @Column(nullable = false)
    private String emoji;

    @Version
    @Column(nullable = false)
    private long version;

    public Batch cloneAtBranch(Long newId, String branch, int stock) {
        return Batch.builder()
            .id(newId)
            .medicine(medicine)
            .generic(generic)
            .sku(sku)
            .barcode(barcode)
            .batchNo(batchNo)
            .branch(branch)
            .expiry(expiry)
            .stock(stock)
            .reorderPoint(reorderPoint)
            .price(price)
            .cost(cost)
            .category(category)
            .supplier(supplier)
            .emoji(emoji)
            .build();
    }
}