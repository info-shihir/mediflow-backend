package com.example.secure.customer.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerResponse {

    private Long id;
    private String customerCode;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private String status;
    private String notes;
}
