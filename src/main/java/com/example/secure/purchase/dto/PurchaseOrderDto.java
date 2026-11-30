package com.example.secure.purchase.dto;

import java.math.BigDecimal;
import java.util.List;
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
public class PurchaseOrderDto {

    private String supplier;
    private String branch;
    private Integer items;
    private List<PurchaseLineDto> lines;
    private BigDecimal total;
    private String user;
    private String role;
}