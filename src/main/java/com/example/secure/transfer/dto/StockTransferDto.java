package com.example.secure.transfer.dto;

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
public class StockTransferDto {

    private String sku;
    private String batch;
    private String from;
    private String to;
    private Integer qty;
    private String notes;
    private String user;
    private String role;
}