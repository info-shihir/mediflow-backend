package com.example.secure.employee.dto.response;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeResponse {

    private Long id;
    private String employeeCode;
    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private String department;
    private String branch;
    private LocalDate joinDate;
    private String status;
    private String linkedUsername;
    private String notes;
}
