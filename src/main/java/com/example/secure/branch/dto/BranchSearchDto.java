package com.example.secure.branch.dto;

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
public class BranchSearchDto {

    private String searchTerm;
    private String status;
    private int page;
    private int size = 200;
}
