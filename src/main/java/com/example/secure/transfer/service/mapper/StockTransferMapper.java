package com.example.secure.transfer.service.mapper;

import com.example.secure.transfer.dto.response.StockTransferResponse;
import com.example.secure.transfer.entity.StockTransfer;
import org.springframework.stereotype.Component;

@Component
public class StockTransferMapper {

    public StockTransferResponse toResponse(StockTransfer entity) {
        StockTransferResponse response = new StockTransferResponse();
        response.setId(entity.getId());
        response.setMedicine(entity.getMedicine());
        response.setFromBranch(entity.getFromBranch());
        response.setToBranch(entity.getToBranch());
        response.setQty(entity.getQty());
        response.setStatus(entity.getStatus());
        response.setBatchId(entity.getBatchId());
        response.setNotes(entity.getNotes());
        return response;
    }
}