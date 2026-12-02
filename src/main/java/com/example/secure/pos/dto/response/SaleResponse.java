package com.example.secure.pos.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleResponse {

    private String id;
    private String date;
    private String customer;
    private Long customerId;
    private String payment;
    private List<SaleItemResponse> items;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal total;
}