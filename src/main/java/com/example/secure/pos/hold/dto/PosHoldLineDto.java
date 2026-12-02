package com.example.secure.pos.hold.dto;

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
public class PosHoldLineDto {

    private Long batchId;
    private Integer qty;
    private String branch;
}
