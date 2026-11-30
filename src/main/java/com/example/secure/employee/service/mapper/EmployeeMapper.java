package com.example.secure.employee.service.mapper;

import com.example.secure.employee.dto.EmployeeDto;
import com.example.secure.employee.dto.response.EmployeeResponse;
import com.example.secure.employee.entity.Employee;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee entity) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(entity.getId());
        response.setEmployeeCode(entity.getEmployeeCode());
        response.setFullName(entity.getFullName());
        response.setEmail(entity.getEmail());
        response.setPhone(entity.getPhone());
        response.setDesignation(entity.getDesignation());
        response.setDepartment(entity.getDepartment());
        response.setBranch(entity.getBranch());
        response.setJoinDate(entity.getJoinDate());
        response.setStatus(entity.getStatus());
        response.setLinkedUsername(entity.getLinkedUsername());
        response.setNotes(entity.getNotes());
        return response;
    }

    public void apply(Employee entity, EmployeeDto dto) {
        entity.setFullName(dto.getFullName().trim());
        entity.setEmail(blankToNull(dto.getEmail()));
        entity.setPhone(blankToNull(dto.getPhone()));
        entity.setDesignation(dto.getDesignation().trim());
        entity.setDepartment(blankToNull(dto.getDepartment()));
        entity.setBranch(dto.getBranch().trim());
        entity.setJoinDate(dto.getJoinDate());
        entity.setStatus(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active");
        entity.setLinkedUsername(blankToNull(dto.getLinkedUsername()));
        entity.setNotes(blankToNull(dto.getNotes()));
    }

    private static String blankToNull(String value) {
        return StringUtils.isNotBlank(value) ? value.trim() : null;
    }
}
