package com.example.secure.prescription.service;

import com.example.secure.common.audit.AuditActorResolver;
import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.pharmacysetting.service.PharmacySettingService;
import com.example.secure.prescription.dto.PrescriptionDispenseDto;
import com.example.secure.prescription.dto.PrescriptionDto;
import com.example.secure.prescription.dto.PrescriptionReviewDto;
import com.example.secure.prescription.dto.PrescriptionSearchDto;
import com.example.secure.prescription.dto.response.PrescriptionResponse;
import com.example.secure.prescription.entity.Prescription;
import com.example.secure.prescription.service.command.PrescriptionCommand;
import com.example.secure.prescription.service.mapper.PrescriptionMapper;
import com.example.secure.prescription.service.query.PrescriptionQueryService;
import com.example.secure.prescription.service.validator.PrescriptionValidatorService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionValidatorService prescriptionValidatorService;
    private final PrescriptionMapper prescriptionMapper;
    private final PrescriptionCommand prescriptionCommand;
    private final PrescriptionQueryService prescriptionQueryService;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;
    private final AuditActorResolver auditActorResolver;
    private final PharmacySettingService pharmacySettingService;

    @Transactional
    public PrescriptionResponse save(PrescriptionDto dto) {
        prescriptionValidatorService.validateCreate(dto);
        Prescription entity = prescriptionMapper.toEntity(dto);
        entity.setId(sequences.nextPrescriptionId());
        entity = prescriptionCommand.saveAndReturn(entity);

        opsAuditService.log(
            auditActorResolver.username(),
            auditActorResolver.role(),
            "Prescription",
            entity.getId(),
            "Registered prescription for " + entity.getPatient()
        );

        return prescriptionMapper.toResponse(entity);
    }

    @Transactional
    public PrescriptionResponse review(PrescriptionReviewDto dto) {
        String id = prescriptionValidatorService.requireReviewId(dto);
        Prescription rx = prescriptionValidatorService.ifFoundByIdReturnElseThrow(id);

        if (dto.getChecks() != null) {
            rx.setCheckIdentity(dto.getChecks().isIdentity());
            rx.setCheckLegibility(dto.getChecks().isLegibility());
            rx.setCheckAllergy(dto.getChecks().isAllergy());
            rx.setCheckAppropriateness(dto.getChecks().isAppropriateness());
        }
        if (dto.getNotes() != null) {
            rx.setNotes(dto.getNotes());
        }

        prescriptionValidatorService.validateReview(dto, rx);
        String outcome = dto.getOutcome();
        if ("Reviewed".equals(outcome)) {
            rx.setStatus("Reviewed");
        } else if ("On hold".equals(outcome)) {
            rx.setStatus("On hold");
        } else if ("Pending review".equals(outcome)) {
            rx.setStatus("Pending review");
        } else {
            throw new UserInformException("Review outcome must be Reviewed, On hold, or Pending review");
        }

        rx = prescriptionCommand.updateAndReturn(rx);

        opsAuditService.log(
            auditActorResolver.username(),
            auditActorResolver.role(),
            "Prescription",
            rx.getId(),
            "Review updated: status set to " + rx.getStatus()
        );

        return prescriptionMapper.toResponse(rx);
    }

    @Transactional
    public PrescriptionResponse dispense(PrescriptionDispenseDto dto) {
        String id = prescriptionValidatorService.requireDispenseId(dto);
        Prescription rx = prescriptionValidatorService.ifFoundByIdReturnElseThrow(id);
        boolean rxVerificationRequired = pharmacySettingService.isRxVerificationRequired();
        prescriptionValidatorService.validateDispense(rx, rxVerificationRequired);
        rx.setStatus("Dispensed");
        rx = prescriptionCommand.updateAndReturn(rx);

        opsAuditService.log(
            auditActorResolver.username(),
            auditActorResolver.role(),
            "Prescription",
            rx.getId(),
            "Dispensed to patient " + rx.getPatient()
        );

        return prescriptionMapper.toResponse(rx);
    }

    @Transactional(readOnly = true)
    public Page<PrescriptionResponse> searchPage(PrescriptionSearchDto searchDto) {
        Page<Prescription> page = prescriptionQueryService.searchPage(searchDto);
        List<PrescriptionResponse> content = page.getContent().stream()
            .map(prescriptionMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> searchList(PrescriptionSearchDto searchDto) {
        return prescriptionQueryService.searchList(searchDto).stream()
            .map(prescriptionMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PrescriptionResponse> searchTerm(PrescriptionSearchDto searchDto) {
        return prescriptionQueryService.searchTerm(searchDto).stream()
            .map(prescriptionMapper::toResponse)
            .collect(Collectors.toList());
    }
}
