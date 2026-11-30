package com.example.secure.returns.dto;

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
public class ReturnRecordDto {

    private String sale;
    private String customer;
    private String item;
    private BigDecimal amount;
    private String reason;
    private String notes;
    private String user;
    private String role;
}