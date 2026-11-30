package com.example.secure.purchase.dto.response;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseLineResponse {

    private String sku;
    private String name;
    private int qty;
    private BigDecimal cost;
    private String supplier;
}