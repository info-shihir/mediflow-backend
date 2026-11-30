package com.example.secure.branch.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BranchResponse {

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
