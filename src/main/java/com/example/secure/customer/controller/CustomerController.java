package com.example.secure.customer.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.customer.dto.CustomerDto;
import com.example.secure.customer.dto.CustomerSearchDto;
import com.example.secure.customer.dto.response.CustomerResponse;
import com.example.secure.customer.service.CustomerService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/customer/setup", produces = {"application/json"})
@RequiredArgsConstructor
public class CustomerController {

    private final ApiResponseEntityFactory responseFactory;
    private final CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'PHARMACIST', 'CASHIER') or hasPermission('Customer', 'create')")
    public ResponseEntity<ApiResponse<CustomerResponse>> save(@RequestBody CustomerDto dto) {
        return responseFactory.saveResponse("Customer saved successfully.", customerService.save(dto));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'PHARMACIST', 'CASHIER') or hasPermission('Customer', 'update')")
    public ResponseEntity<ApiResponse<CustomerResponse>> update(@RequestBody CustomerDto dto) {
        return responseFactory.updateResponse("Customer updated successfully.", customerService.update(dto));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Customer', 'update')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        customerService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'PHARMACIST', 'CASHIER') or hasPermission('Customer', 'read')")
    public ResponseEntity<ApiResponse<Page<CustomerResponse>>> searchPage(@RequestBody CustomerSearchDto searchDto) {
        return responseFactory.getResponse(customerService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'PHARMACIST', 'CASHIER') or hasPermission('Customer', 'read')")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> searchList(@RequestBody CustomerSearchDto searchDto) {
        return responseFactory.getResponse(customerService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'PHARMACIST', 'CASHIER') or hasPermission('Customer', 'read')")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>> searchTerm(@RequestBody CustomerSearchDto searchDto) {
        return responseFactory.getResponse(customerService.searchTerm(searchDto));
    }
}
