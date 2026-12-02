package com.example.secure.pos.service.mapper;

import com.example.secure.common.util.PharmacyFormats;
import com.example.secure.pos.dto.response.SaleAllocResponse;
import com.example.secure.pos.dto.response.SaleItemResponse;
import com.example.secure.pos.dto.response.SaleResponse;
import com.example.secure.pos.entity.Sale;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SaleMapper {

    private final ObjectMapper objectMapper;

    public SaleResponse toResponse(Sale entity) {
        SaleResponse response = new SaleResponse();
        response.setId(entity.getId());
        response.setDate(PharmacyFormats.saleDate(entity.getSaleDate()));
        response.setCustomer(entity.getCustomer());
        response.setCustomerId(entity.getCustomerId());
        response.setPayment(entity.getPayment());
        response.setItems(parseItems(entity.getItemsJson()));
        response.setSubtotal(entity.getSubtotal());
        response.setDiscount(entity.getDiscount());
        response.setTotal(entity.getTotal());
        return response;
    }

    public String serializeItems(List<SaleItemResponse> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (Exception e) {
            throw new com.example.secure.common.exception.UserInformException("Unable to persist sale items");
        }
    }

    private List<SaleItemResponse> parseItems(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public SaleAllocResponse toAllocResponse(long batchId, String batch, int qty, String expiry, String branch) {
        SaleAllocResponse alloc = new SaleAllocResponse();
        alloc.setBatchId(batchId);
        alloc.setBatch(batch);
        alloc.setQty(qty);
        alloc.setExpiry(expiry);
        alloc.setBranch(branch);
        return alloc;
    }

    public SaleItemResponse toItemResponse(
        String name,
        String sku,
        int qty,
        java.math.BigDecimal price,
        List<SaleAllocResponse> alloc
    ) {
        SaleItemResponse item = new SaleItemResponse();
        item.setName(name);
        item.setSku(sku);
        item.setQty(qty);
        item.setPrice(price);
        item.setAlloc(CollectionUtils.isNotEmpty(alloc) ? alloc : Collections.emptyList());
        return item;
    }
}