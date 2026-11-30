package com.example.secure.pos.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleAllocResponse {

    private long batchId;
    private String batch;
    private int qty;
    private String expiry;
    private String branch;
}