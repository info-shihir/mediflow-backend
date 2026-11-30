package com.example.secure.prescription.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.prescription.dto.PrescriptionDispenseDto;
import com.example.secure.prescription.dto.PrescriptionDto;
import com.example.secure.prescription.dto.PrescriptionReviewDto;
import com.example.secure.prescription.dto.PrescriptionSearchDto;
import com.example.secure.prescription.dto.response.PrescriptionResponse;
import com.example.secure.prescription.service.PrescriptionService;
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
@RequestMapping(path = "/api/prescription/prescription", produces = {"application/json"})
@RequiredArgsConstructor
public class PrescriptionController {

    private final ApiResponseEntityFactory responseFactory;
    private final PrescriptionService prescriptionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'create')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> save(@RequestBody PrescriptionDto dto) {
        return responseFactory.saveResponse("Prescription registered successfully.", prescriptionService.save(dto));
    }

    @PostMapping("/review")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'update')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> review(@RequestBody PrescriptionReviewDto dto) {
        return responseFactory.updateResponse("Prescription review updated.", prescriptionService.review(dto));
    }

    @PostMapping("/dispense")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'update')")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> dispense(@RequestBody PrescriptionDispenseDto dto) {
        return responseFactory.updateResponse("Prescription dispensed.", prescriptionService.dispense(dto));
    }

    @PostMapping("/search-page")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'read')")
    public ResponseEntity<ApiResponse<Page<PrescriptionResponse>>> searchPage(
        @RequestBody PrescriptionSearchDto searchDto) {
        return responseFactory.getResponse(prescriptionService.searchPage(searchDto));
    }

    @PostMapping("/search-list")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'read')")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> searchList(
        @RequestBody PrescriptionSearchDto searchDto) {
        return responseFactory.getResponse(prescriptionService.searchList(searchDto));
    }

    @PostMapping("/search-term")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Prescription', 'read')")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> searchTerm(
        @RequestBody PrescriptionSearchDto searchDto) {
        return responseFactory.getResponse(prescriptionService.searchTerm(searchDto));
    }
}