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
public class BranchDto {

    private Long id;
    private String branchCode;
    private String name;
    private String address;
    private String contactNumber;
    private String email;
    private String managerName;
    private String status;
    private String notes;
}
