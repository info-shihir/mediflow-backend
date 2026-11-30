package com.example.secure.pos.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.pos.dto.SaleDto;
import com.example.secure.pos.dto.SaleSearchDto;
import com.example.secure.pos.dto.response.SaleResponse;
import com.example.secure.pos.service.SaleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/pos/sale", produces = {"application/json"})
@RequiredArgsConstructor
public class SaleController {

    private final ApiResponseEntityFactory responseFactory;
    private final SaleService saleService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'create')")
    public ResponseEntity<ApiResponse<SaleResponse>> save(@RequestBody SaleDto dto) {
        return responseFactory.saveResponse("Sale completed successfully.", saleService.save(dto));
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'read')")
    public ResponseEntity<ApiResponse<Page<SaleResponse>>> searchPage(@RequestBody SaleSearchDto searchDto) {
        return responseFactory.getResponse(saleService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'read')")
    public ResponseEntity<ApiResponse<List<SaleResponse>>> searchList(@RequestBody SaleSearchDto searchDto) {
        return responseFactory.getResponse(saleService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Sale', 'read')")
    public ResponseEntity<ApiResponse<List<SaleResponse>>> searchTerm(@RequestBody SaleSearchDto searchDto) {
        return responseFactory.getResponse(saleService.searchTerm(searchDto));
    }
}