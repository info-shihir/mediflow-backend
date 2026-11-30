package com.example.secure.employee.dto;

import java.time.LocalDate;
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
public class EmployeeDto {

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
