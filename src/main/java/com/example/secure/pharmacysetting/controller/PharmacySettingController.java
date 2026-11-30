package com.example.secure.pharmacysetting.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.pharmacysetting.dto.PharmacySettingDto;
import com.example.secure.pharmacysetting.dto.response.PharmacySettingResponse;
import com.example.secure.pharmacysetting.service.PharmacySettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/pharmacy/setting", produces = {"application/json"})
@RequiredArgsConstructor
public class PharmacySettingController {

    private final ApiResponseEntityFactory responseFactory;
    private final PharmacySettingService pharmacySettingService;

    @GetMapping
    @PreAuthorize(
        "hasRole('ADMIN') or hasPermission('Pharmacy_setting', 'read') or hasPermission('Batch', 'read') "
            + "or hasPermission('Sale', 'read')"
    )
    public ResponseEntity<ApiResponse<PharmacySettingResponse>> get() {
        return responseFactory.getResponse(pharmacySettingService.get());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Pharmacy_setting', 'update')")
    public ResponseEntity<ApiResponse<PharmacySettingResponse>> update(@RequestBody PharmacySettingDto dto) {
        return responseFactory.updateResponse(
            "Pharmacy settings updated successfully.",
            pharmacySettingService.update(dto)
        );
    }
}
