package com.example.secure.purchase.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseOrderResponse {

    private String id;
    private String supplier;
    private String branch;
    private int items;
    private List<PurchaseLineResponse> lines;
    private BigDecimal total;
    private String status;
}