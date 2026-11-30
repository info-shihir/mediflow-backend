package com.example.secure.purchase.dto;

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
public class PurchaseLineDto {

    private String sku;
    private String name;
    private int qty;
    private BigDecimal cost;
    private String supplier;
}