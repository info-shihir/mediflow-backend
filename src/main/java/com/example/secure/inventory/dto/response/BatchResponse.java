package com.example.secure.inventory.dto.response;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BatchResponse {

    private Long id;
    private String medicine;
    private String generic;
    private String sku;
    private String barcode;
    private String batch;
    private String branch;
    private String expiry;
    private int stock;
    private int reorder;
    private BigDecimal price;
    private BigDecimal cost;
    private String category;
    private String supplier;
    private String emoji;
}