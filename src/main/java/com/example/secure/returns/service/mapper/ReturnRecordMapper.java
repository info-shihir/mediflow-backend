package com.example.secure.returns.service.mapper;

import com.example.secure.returns.dto.response.ReturnRecordResponse;
import com.example.secure.returns.entity.ReturnRecord;
import org.springframework.stereotype.Component;

@Component
public class ReturnRecordMapper {

    public ReturnRecordResponse toResponse(ReturnRecord entity) {
        ReturnRecordResponse response = new ReturnRecordResponse();
        response.setId(entity.getId());
        response.setSaleRef(entity.getSaleRef());
        response.setCustomer(entity.getCustomer());
        response.setItem(entity.getItem());
        response.setAmount(entity.getAmount());
        response.setReason(entity.getReason());
        response.setStatus(entity.getStatus());
        response.setNotes(entity.getNotes());
        return response;
    }
}