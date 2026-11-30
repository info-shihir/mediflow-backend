package com.example.secure.returns.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReturnRecordResponse {

    private String id;

    @JsonProperty("sale")
    private String saleRef;

    private String customer;
    private String item;
    private BigDecimal amount;
    private String reason;
    private String status;
    private String notes;
}