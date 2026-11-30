package com.example.secure.transfer.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.transfer.dto.StockTransferDto;
import com.example.secure.transfer.dto.StockTransferSearchDto;
import com.example.secure.transfer.dto.TransferReceiveDto;
import com.example.secure.transfer.dto.response.StockTransferResponse;
import com.example.secure.transfer.service.StockTransferService;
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
@RequestMapping(path = "/api/transfer/stock", produces = {"application/json"})
@RequiredArgsConstructor
public class StockTransferController {

    private final ApiResponseEntityFactory responseFactory;
    private final StockTransferService stockTransferService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Transfer', 'create')")
    public ResponseEntity<ApiResponse<StockTransferResponse>> save(@RequestBody StockTransferDto dto) {
        return responseFactory.saveResponse("Stock transfer created.", stockTransferService.save(dto));
    }

    @PostMapping("/receive")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Transfer', 'update')")
    public ResponseEntity<ApiResponse<StockTransferResponse>> receive(@RequestBody TransferReceiveDto dto) {
        return responseFactory.updateResponse("Stock transfer received.", stockTransferService.receive(dto));
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Transfer', 'read')")
    public ResponseEntity<ApiResponse<Page<StockTransferResponse>>> searchPage(
        @RequestBody StockTransferSearchDto searchDto) {
        return responseFactory.getResponse(stockTransferService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Transfer', 'read')")
    public ResponseEntity<ApiResponse<List<StockTransferResponse>>> searchList(
        @RequestBody StockTransferSearchDto searchDto) {
        return responseFactory.getResponse(stockTransferService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Transfer', 'read')")
    public ResponseEntity<ApiResponse<List<StockTransferResponse>>> searchTerm(
        @RequestBody StockTransferSearchDto searchDto) {
        return responseFactory.getResponse(stockTransferService.searchTerm(searchDto));
    }
}