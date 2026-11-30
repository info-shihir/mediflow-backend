package com.example.secure.returns.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.returns.dto.ReturnRecordDto;
import com.example.secure.returns.dto.ReturnRecordSearchDto;
import com.example.secure.returns.dto.ReturnStatusDto;
import com.example.secure.returns.dto.response.ReturnRecordResponse;
import com.example.secure.returns.service.ReturnRecordService;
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
@RequestMapping(path = "/api/returns/return", produces = {"application/json"})
@RequiredArgsConstructor
public class ReturnRecordController {

    private final ApiResponseEntityFactory responseFactory;
    private final ReturnRecordService returnRecordService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Return', 'create')")
    public ResponseEntity<ApiResponse<ReturnRecordResponse>> save(@RequestBody ReturnRecordDto dto) {
        return responseFactory.saveResponse("Return record submitted.", returnRecordService.save(dto));
    }

    @PostMapping("/status")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Return', 'update')")
    public ResponseEntity<ApiResponse<ReturnRecordResponse>> updateStatus(@RequestBody ReturnStatusDto dto) {
        return responseFactory.updateResponse("Return status updated.", returnRecordService.updateStatus(dto));
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Return', 'read')")
    public ResponseEntity<ApiResponse<Page<ReturnRecordResponse>>> searchPage(
        @RequestBody ReturnRecordSearchDto searchDto) {
        return responseFactory.getResponse(returnRecordService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Return', 'read')")
    public ResponseEntity<ApiResponse<List<ReturnRecordResponse>>> searchList(
        @RequestBody ReturnRecordSearchDto searchDto) {
        return responseFactory.getResponse(returnRecordService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Return', 'read')")
    public ResponseEntity<ApiResponse<List<ReturnRecordResponse>>> searchTerm(
        @RequestBody ReturnRecordSearchDto searchDto) {
        return responseFactory.getResponse(returnRecordService.searchTerm(searchDto));
    }
}