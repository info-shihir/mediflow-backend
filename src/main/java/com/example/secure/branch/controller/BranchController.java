package com.example.secure.branch.controller;

import com.example.secure.branch.dto.BranchDto;
import com.example.secure.branch.dto.BranchSearchDto;
import com.example.secure.branch.dto.response.BranchResponse;
import com.example.secure.branch.service.BranchService;
import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping(path = "/api/branch/setup", produces = {"application/json"})
@RequiredArgsConstructor
public class BranchController {

    private final ApiResponseEntityFactory responseFactory;
    private final BranchService branchService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Branch_setting', 'create')")
    public ResponseEntity<ApiResponse<BranchResponse>> save(@RequestBody BranchDto dto) {
        return responseFactory.saveResponse("Branch saved successfully.", branchService.save(dto));
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Branch_setting', 'update')")
    public ResponseEntity<ApiResponse<BranchResponse>> update(@RequestBody BranchDto dto) {
        return responseFactory.updateResponse("Branch updated successfully.", branchService.update(dto));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Branch_setting', 'update')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        branchService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/search-list")
    @PreAuthorize(
        "hasRole('ADMIN') or hasPermission('Branch_setting', 'read') or hasPermission('Batch', 'read') "
            + "or hasPermission('Sale', 'read') or hasPermission('Purchase', 'read') "
            + "or hasPermission('Transfer', 'read') or hasPermission('Employee', 'read')"
    )
    public ResponseEntity<ApiResponse<List<BranchResponse>>> searchList(
        @RequestBody(required = false) BranchSearchDto searchDto
    ) {
        return responseFactory.getResponse(branchService.searchList(searchDto));
    }
}
