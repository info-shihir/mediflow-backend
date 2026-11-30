package com.example.secure.purchase.service.mapper;

import com.example.secure.purchase.dto.PurchaseLineDto;
import com.example.secure.purchase.dto.response.PurchaseLineResponse;
import com.example.secure.purchase.dto.response.PurchaseOrderResponse;
import com.example.secure.purchase.entity.PurchaseOrder;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PurchaseOrderMapper {

    private final ObjectMapper objectMapper;

    public PurchaseOrderResponse toResponse(PurchaseOrder entity) {
        PurchaseOrderResponse response = new PurchaseOrderResponse();
        response.setId(entity.getId());
        response.setSupplier(entity.getSupplier());
        response.setBranch(entity.getBranch());
        response.setItems(entity.getItemsCount());
        response.setLines(parseLines(entity.getLinesJson()));
        response.setTotal(entity.getTotal());
        response.setStatus(entity.getStatus());
        return response;
    }

    public String serializeLines(List<PurchaseLineDto> lines) {
        try {
            return objectMapper.writeValueAsString(lines != null ? lines : Collections.emptyList());
        } catch (Exception e) {
            throw new com.example.secure.common.exception.UserInformException("Invalid purchase order lines");
        }
    }

    public List<PurchaseLineDto> deserializeLines(String json) {
        try {
            if (json == null || json.isBlank() || "[]".equals(json)) {
                return Collections.emptyList();
            }
            List<PurchaseLineDto> parsed = objectMapper.readValue(json, new TypeReference<>() {});
            return parsed != null ? parsed : Collections.emptyList();
        } catch (Exception e) {
            throw new com.example.secure.common.exception.UserInformException("Invalid purchase order lines");
        }
    }

    private List<PurchaseLineResponse> parseLines(String json) {
        try {
            if (json == null || json.isBlank() || "[]".equals(json)) {
                return Collections.emptyList();
            }
            List<PurchaseLineResponse> parsed = objectMapper.readValue(json, new TypeReference<>() {});
            return parsed != null ? parsed : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public List<PurchaseLineResponse> toLineResponses(List<PurchaseLineDto> lines) {
        if (lines == null) {
            return Collections.emptyList();
        }
        return lines.stream().map(line -> {
            PurchaseLineResponse r = new PurchaseLineResponse();
            BeanUtils.copyProperties(line, r);
            return r;
        }).collect(Collectors.toList());
    }
}