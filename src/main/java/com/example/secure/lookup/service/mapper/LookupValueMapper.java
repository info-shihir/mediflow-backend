package com.example.secure.lookup.service.mapper;

import com.example.secure.lookup.LookupType;
import com.example.secure.lookup.dto.LookupValueDto;
import com.example.secure.lookup.dto.response.LookupTypeResponse;
import com.example.secure.lookup.dto.response.LookupValueResponse;
import com.example.secure.lookup.entity.LookupValue;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class LookupValueMapper {

    public LookupTypeResponse toTypeResponse(LookupType type) {
        return LookupTypeResponse.builder()
            .name(type.name())
            .code(type.getCode())
            .label(type.getLabel())
            .description(type.getDescription())
            .build();
    }

    public LookupValueResponse toResponse(LookupValue entity) {
        LookupType type = entity.getLookupType();
        return LookupValueResponse.builder()
            .id(entity.getId())
            .lookupType(type.name())
            .lookupTypeCode(type.getCode())
            .lookupTypeLabel(type.getLabel())
            .value(entity.getValue())
            .sortOrder(entity.getSortOrder())
            .enabled(entity.getEnabled())
            .build();
    }

    public void applyCreate(LookupValue entity, LookupValueDto dto, LookupType type, int sortOrder) {
        entity.setLookupType(type);
        entity.setValue(dto.getValue().trim());
        entity.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : sortOrder);
        entity.setEnabled(true);
    }

    public void applyUpdate(LookupValue entity, LookupValueDto dto) {
        if (StringUtils.isNotBlank(dto.getValue())) {
            entity.setValue(dto.getValue().trim());
        }
        if (dto.getSortOrder() != null) {
            entity.setSortOrder(dto.getSortOrder());
        }
    }
}
