package com.example.secure.pos.hold.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.pos.hold.dto.PosHoldUpsertDto;
import com.example.secure.pos.hold.dto.response.PosHoldResponse;
import com.example.secure.pos.hold.service.PosStockHoldService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/pos/hold", produces = {"application/json"})
@RequiredArgsConstructor
public class PosHoldController {

    private final ApiResponseEntityFactory responseFactory;
    private final PosStockHoldService holdService;

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'create')")
    public ResponseEntity<ApiResponse<PosHoldResponse>> upsert(@RequestBody PosHoldUpsertDto dto) {
        return responseFactory.updateResponse("Stock hold synced.", holdService.upsert(dto));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'create')")
    public ResponseEntity<ApiResponse<String>> clear(@RequestParam String holdToken) {
        holdService.clear(holdToken);
        return responseFactory.deleteResponse();
    }
}
