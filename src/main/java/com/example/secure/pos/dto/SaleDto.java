package com.example.secure.pos.dto;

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
public class SaleDto {

    private String customer;
    /** Optional FK to customers master; display name still stored in customer. */
    private Long customerId;
    private String payment;
    /** Optional selling branch; when set, FEFO allocation is limited to this branch. */
    private String branch;
    /** Soft-hold token for the open POS session completing this sale. */
    private String holdToken;
    private List<SaleCartItemDto> items;
    private BigDecimal discount;
    private String user;
    private String role;
}