package com.example.secure.purchase.entity;

import com.example.secure.common.entity.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "purchase_orders")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrder extends Auditable {

    @Id
    private String id;

    @Column(nullable = false)
    private String supplier;

    @Column(nullable = false)
    private String branch;

    @Column(name = "items_count", nullable = false)
    private int itemsCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "lines_json", nullable = false, columnDefinition = "jsonb")
    private String linesJson;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(nullable = false)
    private String status;
}