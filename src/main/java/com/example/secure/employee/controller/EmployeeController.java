package com.example.secure.employee.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.employee.dto.EmployeeDto;
import com.example.secure.employee.dto.EmployeeSearchDto;
import com.example.secure.employee.dto.response.EmployeeResponse;
import com.example.secure.employee.service.EmployeeService;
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
@RequestMapping(path = "/api/employee/setup", produces = {"application/json"})
@RequiredArgsConstructor
public class EmployeeController {

    private final ApiResponseEntityFactory responseFactory;
    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'create')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> save(@RequestBody EmployeeDto dto) {
        return responseFactory.saveResponse("Employee saved successfully.", employeeService.save(dto));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'update')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> update(@RequestBody EmployeeDto dto) {
        return responseFactory.updateResponse("Employee updated successfully.", employeeService.update(dto));
    }

    @DeleteMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'update')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        employeeService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'read')")
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> searchPage(@RequestBody EmployeeSearchDto searchDto) {
        return responseFactory.getResponse(employeeService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'read')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> searchList(@RequestBody EmployeeSearchDto searchDto) {
        return responseFactory.getResponse(employeeService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER') or hasPermission('Employee', 'read')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> searchTerm(@RequestBody EmployeeSearchDto searchDto) {
        return responseFactory.getResponse(employeeService.searchTerm(searchDto));
    }
}
