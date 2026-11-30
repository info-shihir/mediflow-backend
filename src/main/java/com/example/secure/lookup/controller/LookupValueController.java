package com.example.secure.lookup.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.lookup.dto.LookupValueDto;
import com.example.secure.lookup.dto.LookupValueSearchDto;
import com.example.secure.lookup.dto.response.LookupTypeResponse;
import com.example.secure.lookup.dto.response.LookupValueResponse;
import com.example.secure.lookup.service.LookupValueService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/lookup", produces = {"application/json"})
@RequiredArgsConstructor
public class LookupValueController {

    private final ApiResponseEntityFactory responseFactory;
    private final LookupValueService lookupValueService;

    /** Returns all {@link com.example.secure.lookup.LookupType} enum values for UI grouping. */
    @GetMapping("/types")
    @PreAuthorize(
        "hasRole('ADMIN') or hasPermission('Lookup_setting', 'read') or hasPermission('Batch', 'read') "
            + "or hasPermission('Sale', 'read') or hasPermission('Purchase', 'read')"
    )
    public ResponseEntity<ApiResponse<List<LookupTypeResponse>>> listTypes() {
        return responseFactory.getResponse(lookupValueService.listTypes());
    }

    @PostMapping("/value")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Lookup_setting', 'update')")
    public ResponseEntity<ApiResponse<LookupValueResponse>> save(@RequestBody LookupValueDto dto) {
        return responseFactory.saveResponse("Lookup value saved successfully.", lookupValueService.save(dto));
    }

    @PutMapping("/value")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Lookup_setting', 'update')")
    public ResponseEntity<ApiResponse<LookupValueResponse>> update(@RequestBody LookupValueDto dto) {
        return responseFactory.updateResponse("Lookup value updated successfully.", lookupValueService.update(dto));
    }

    @DeleteMapping("/value")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Lookup_setting', 'update')")
    public ResponseEntity<ApiResponse<String>> delete(@RequestParam Long id) {
        lookupValueService.delete(id);
        return responseFactory.deleteResponse();
    }

    @PostMapping("/value/search-list")
    @PreAuthorize(
        "hasRole('ADMIN') or hasPermission('Lookup_setting', 'read') or hasPermission('Batch', 'read') "
            + "or hasPermission('Sale', 'read') or hasPermission('Purchase', 'read')"
    )
    public ResponseEntity<ApiResponse<List<LookupValueResponse>>> searchList(
        @RequestBody(required = false) LookupValueSearchDto searchDto
    ) {
        return responseFactory.getResponse(lookupValueService.searchList(searchDto));
    }
}
