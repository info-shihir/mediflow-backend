package com.example.secure.inventory.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.inventory.dto.BatchDto;
import com.example.secure.inventory.dto.BatchSearchDto;
import com.example.secure.inventory.dto.response.BatchResponse;
import com.example.secure.inventory.service.BatchService;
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
@RequestMapping(path = "/api/inventory/batch", produces = {"application/json"})
@RequiredArgsConstructor
public class BatchController {

    private final ApiResponseEntityFactory responseFactory;
    private final BatchService batchService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'create')")
    public ResponseEntity<ApiResponse<BatchResponse>> save(@RequestBody BatchDto dto) {
        return responseFactory.saveResponse("Batch saved successfully.", batchService.save(dto));
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'update')")
    public ResponseEntity<ApiResponse<BatchResponse>> update(@RequestBody BatchDto dto) {
        return responseFactory.updateResponse("Batch updated successfully.", batchService.update(dto));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'update')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        batchService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'read')")
    public ResponseEntity<ApiResponse<Page<BatchResponse>>> searchPage(@RequestBody BatchSearchDto searchDto) {
        return responseFactory.getResponse(batchService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'read')")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> searchList(@RequestBody BatchSearchDto searchDto) {
        return responseFactory.getResponse(batchService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Batch', 'read')")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> searchTerm(@RequestBody BatchSearchDto searchDto) {
        return responseFactory.getResponse(batchService.searchTerm(searchDto));
    }
}