package com.example.secure.inventory.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchDto {

    private Long id;
    private String medicine;
    private String generic;
    private String sku;
    private String barcode;
    /** API field mapped to entity {@code batchNo}. */
    private String batch;
    private String branch;
    /** ISO local date {@code yyyy-MM-dd}. */
    private String expiry;
    private Integer stock;
    /** API field mapped to entity {@code reorderPoint}. */
    private Integer reorder;
    private BigDecimal price;
    private BigDecimal cost;
    private String category;
    private String supplier;
    private String emoji;
    private Boolean enabled;
    /** Optional audit note fields (request body). */
    private String user;
    private String role;
}