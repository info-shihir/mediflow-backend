package com.example.secure.customer.service.mapper;

import com.example.secure.customer.dto.CustomerDto;
import com.example.secure.customer.dto.response.CustomerResponse;
import com.example.secure.customer.entity.Customer;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer entity) {
        CustomerResponse response = new CustomerResponse();
        response.setId(entity.getId());
        response.setCustomerCode(entity.getCustomerCode());
        response.setFullName(entity.getFullName());
        response.setPhone(entity.getPhone());
        response.setEmail(entity.getEmail());
        response.setAddress(entity.getAddress());
        response.setStatus(entity.getStatus());
        response.setNotes(entity.getNotes());
        return response;
    }

    public void apply(Customer entity, CustomerDto dto) {
        entity.setFullName(dto.getFullName().trim());
        entity.setPhone(blankToNull(dto.getPhone()));
        entity.setEmail(blankToNull(dto.getEmail()));
        entity.setAddress(blankToNull(dto.getAddress()));
        entity.setStatus(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active");
        entity.setNotes(blankToNull(dto.getNotes()));
    }

    private static String blankToNull(String value) {
        return StringUtils.isNotBlank(value) ? value.trim() : null;
    }
}
