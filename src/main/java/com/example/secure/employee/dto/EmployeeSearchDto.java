package com.example.secure.employee.dto;

import com.example.secure.common.dto.SearchDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSearchDto extends SearchDto {

    private Long id;
    private List<Long> idList;
    private String employeeCode;
    private String fullName;
    private String branch;
    private String status;
    private String designation;
    private String searchTerm;
    private Boolean enabled;
}
