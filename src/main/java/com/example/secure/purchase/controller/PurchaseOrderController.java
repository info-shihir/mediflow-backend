package com.example.secure.purchase.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.purchase.dto.PurchaseOrderDto;
import com.example.secure.purchase.dto.PurchaseOrderSearchDto;
import com.example.secure.purchase.dto.PurchaseReceiveDto;
import com.example.secure.purchase.dto.response.PurchaseOrderResponse;
import com.example.secure.purchase.service.PurchaseOrderService;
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
@RequestMapping(path = "/api/purchase/order", produces = {"application/json"})
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final ApiResponseEntityFactory responseFactory;
    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Purchase', 'create')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> save(@RequestBody PurchaseOrderDto dto) {
        return responseFactory.saveResponse("Purchase order created.", purchaseOrderService.save(dto));
    }

    @PostMapping("/receive")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Purchase', 'update')")
    public ResponseEntity<ApiResponse<PurchaseOrderResponse>> receive(@RequestBody PurchaseReceiveDto dto) {
        return responseFactory.updateResponse("Purchase order received.", purchaseOrderService.receive(dto));
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Purchase', 'read')")
    public ResponseEntity<ApiResponse<Page<PurchaseOrderResponse>>> searchPage(
        @RequestBody PurchaseOrderSearchDto searchDto) {
        return responseFactory.getResponse(purchaseOrderService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Purchase', 'read')")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> searchList(
        @RequestBody PurchaseOrderSearchDto searchDto) {
        return responseFactory.getResponse(purchaseOrderService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Purchase', 'read')")
    public ResponseEntity<ApiResponse<List<PurchaseOrderResponse>>> searchTerm(
        @RequestBody PurchaseOrderSearchDto searchDto) {
        return responseFactory.getResponse(purchaseOrderService.searchTerm(searchDto));
    }
}