package com.example.secure.transfer.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockTransferResponse {

    private String id;
    private String medicine;

    @JsonProperty("from")
    private String fromBranch;

    @JsonProperty("to")
    private String toBranch;

    private int qty;
    private String status;
    private long batchId;
    private String notes;
}