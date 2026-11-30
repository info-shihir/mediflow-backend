package com.example.secure.opsaudit.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.opsaudit.dto.OpsAuditSearchDto;
import com.example.secure.opsaudit.dto.response.OpsAuditResponse;
import com.example.secure.opsaudit.entity.OpsAuditLog;
import com.example.secure.opsaudit.service.mapper.OpsAuditMapper;
import com.example.secure.opsaudit.service.query.OpsAuditQueryService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/opsaudit/log", produces = {"application/json"})
@RequiredArgsConstructor
public class OpsAuditController {

    private final ApiResponseEntityFactory responseFactory;
    private final OpsAuditQueryService opsAuditQueryService;
    private final OpsAuditMapper opsAuditMapper;

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Ops_audit', 'read')")
    public ResponseEntity<ApiResponse<Page<OpsAuditResponse>>> searchPage(@RequestBody OpsAuditSearchDto searchDto) {
        Page<OpsAuditLog> page = opsAuditQueryService.searchPage(searchDto);
        List<OpsAuditResponse> content = page.getContent().stream()
            .map(opsAuditMapper::toResponse)
            .collect(Collectors.toList());
        Page<OpsAuditResponse> mapped = new PageImpl<>(content, page.getPageable(), page.getTotalElements());
        return responseFactory.getResponse(mapped);
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Ops_audit', 'read')")
    public ResponseEntity<ApiResponse<List<OpsAuditResponse>>> searchList(@RequestBody OpsAuditSearchDto searchDto) {
        List<OpsAuditResponse> list = opsAuditQueryService.searchList(searchDto).stream()
            .map(opsAuditMapper::toResponse)
            .collect(Collectors.toList());
        return responseFactory.getResponse(list);
    }
}