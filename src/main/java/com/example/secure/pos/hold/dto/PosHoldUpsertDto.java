package com.example.secure.pos.hold.dto;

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
public class PosHoldUpsertDto {

    private String holdToken;
    private Long customerId;
    private List<PosHoldLineDto> lines;
}
