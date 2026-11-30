package com.example.secure.pos.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemResponse {

    private String name;
    private String sku;
    private int qty;
    private BigDecimal price;
    private List<SaleAllocResponse> alloc;
}