package com.example.secure.branch.service.mapper;

import com.example.secure.branch.dto.BranchDto;
import com.example.secure.branch.dto.response.BranchResponse;
import com.example.secure.branch.entity.Branch;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public BranchResponse toResponse(Branch entity) {
        BranchResponse response = new BranchResponse();
        response.setId(entity.getId());
        response.setBranchCode(entity.getBranchCode());
        response.setName(entity.getName());
        response.setAddress(entity.getAddress());
        response.setContactNumber(entity.getContactNumber());
        response.setEmail(entity.getEmail());
        response.setManagerName(entity.getManagerName());
        response.setStatus(entity.getStatus());
        response.setNotes(entity.getNotes());
        return response;
    }

    public void apply(Branch entity, BranchDto dto) {
        entity.setName(dto.getName().trim());
        entity.setAddress(blankToNull(dto.getAddress()));
        entity.setContactNumber(blankToNull(dto.getContactNumber()));
        entity.setEmail(blankToNull(dto.getEmail()));
        entity.setManagerName(blankToNull(dto.getManagerName()));
        entity.setStatus(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active");
        entity.setNotes(blankToNull(dto.getNotes()));
    }

    private static String blankToNull(String value) {
        return StringUtils.isNotBlank(value) ? value.trim() : null;
    }
}
