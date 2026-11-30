package com.example.secure.inventory.service.mapper;

import com.example.secure.common.util.PharmacyFormats;
import com.example.secure.inventory.dto.BatchDto;
import com.example.secure.inventory.dto.response.BatchResponse;
import com.example.secure.inventory.entity.Batch;
import java.time.LocalDate;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class BatchMapper {

    public Batch toEntity(BatchDto dto) {
        Batch entity = new Batch();
        // Exclude stock (Integer -> primitive int) so null stock does not throw on create;
        // BatchService.applyCreateDefaults sets stock and other defaults.
        BeanUtils.copyProperties(dto, entity, "batch", "reorder", "expiry", "user", "role", "stock");
        if (StringUtils.isNotBlank(dto.getBatch())) {
            entity.setBatchNo(dto.getBatch().trim());
        }
        if (dto.getReorder() != null) {
            entity.setReorderPoint(dto.getReorder());
        }
        if (StringUtils.isNotBlank(dto.getExpiry())) {
            entity.setExpiry(LocalDate.parse(dto.getExpiry().trim()));
        }
        return entity;
    }

    public BatchResponse toResponse(Batch entity) {
        BatchResponse response = new BatchResponse();
        BeanUtils.copyProperties(entity, response, "batchNo", "reorderPoint", "expiry");
        response.setBatch(entity.getBatchNo());
        response.setReorder(entity.getReorderPoint());
        response.setExpiry(PharmacyFormats.expiry(entity.getExpiry()));
        return response;
    }

    public BatchDto toDto(Batch entity) {
        BatchDto dto = new BatchDto();
        BeanUtils.copyProperties(entity, dto, "batchNo", "reorderPoint", "expiry");
        dto.setBatch(entity.getBatchNo());
        dto.setReorder(entity.getReorderPoint());
        dto.setExpiry(PharmacyFormats.expiry(entity.getExpiry()));
        return dto;
    }
}