package com.example.secure.order.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.order.dto.OrderDto;
import com.example.secure.order.dto.OrderSearchDto;
import com.example.secure.order.dto.response.OrderResponse;
import com.example.secure.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/order", produces = {"application/json"})
@RequiredArgsConstructor
public class OrderController {

    private final ApiResponseEntityFactory responseFactory;
    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Order', 'create')")
    public ResponseEntity<ApiResponse<OrderResponse>> save(@Valid @RequestBody OrderDto dto, Authentication auth) {
        return responseFactory.saveResponse("Order created successfully.", orderService.save(dto, auth));
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission(#dto.id, 'Order', 'update')")
    public ResponseEntity<ApiResponse<OrderResponse>> update(@RequestBody OrderDto dto) {
        return responseFactory.updateResponse("Order updated successfully.", orderService.update(dto.getId(), dto));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission(#id, 'Order', 'delete')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        orderService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Order', 'read')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> searchPage(
        @RequestBody OrderSearchDto searchDto,
        Authentication auth) {
        return responseFactory.getResponse(orderService.searchPage(searchDto, auth));
    }
}