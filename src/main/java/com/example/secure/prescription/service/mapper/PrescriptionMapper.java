package com.example.secure.prescription.service.mapper;

import com.example.secure.common.util.PharmacyFormats;
import com.example.secure.prescription.dto.PrescriptionChecksDto;
import com.example.secure.prescription.dto.PrescriptionDto;
import com.example.secure.prescription.dto.response.PrescriptionResponse;
import com.example.secure.prescription.entity.Prescription;
import java.time.LocalDate;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class PrescriptionMapper {

    public Prescription toEntity(PrescriptionDto dto) {
        Prescription entity = new Prescription();
        entity.setPatient(dto.getPatient() != null ? dto.getPatient().trim() : "");
        entity.setDoctor(dto.getDoctor() != null ? dto.getDoctor().trim() : "");
        entity.setRxDate(StringUtils.isNotBlank(dto.getDate())
            ? LocalDate.parse(dto.getDate().trim())
            : LocalDate.now());
        entity.setItemsCount(Math.max(1, dto.getItems() != null ? dto.getItems() : 1));
        entity.setStatus("Pending review");
        entity.setNotes(StringUtils.isNotBlank(dto.getNotes())
            ? dto.getNotes()
            : "Awaiting initial pharmacist verification");
        entity.setMedicines(dto.getMedicines() != null ? dto.getMedicines() : "");
        return entity;
    }

    public PrescriptionResponse toResponse(Prescription entity) {
        PrescriptionResponse response = new PrescriptionResponse();
        response.setId(entity.getId());
        response.setPatient(entity.getPatient());
        response.setDoctor(entity.getDoctor());
        response.setDate(PharmacyFormats.rxDate(entity.getRxDate()));
        response.setItems(entity.getItemsCount());
        response.setStatus(entity.getStatus());
        response.setNotes(entity.getNotes());
        response.setChecks(new PrescriptionChecksDto(
            entity.isCheckIdentity(),
            entity.isCheckLegibility(),
            entity.isCheckAllergy(),
            entity.isCheckAppropriateness()
        ));
        response.setMedicines(entity.getMedicines());
        return response;
    }
}