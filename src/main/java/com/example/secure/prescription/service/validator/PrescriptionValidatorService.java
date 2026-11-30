package com.example.secure.prescription.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.prescription.dto.PrescriptionDto;
import com.example.secure.prescription.dto.PrescriptionDispenseDto;
import com.example.secure.prescription.dto.PrescriptionReviewDto;
import com.example.secure.prescription.entity.Prescription;
import com.example.secure.prescription.repository.PrescriptionRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrescriptionValidatorService {

    private final PrescriptionRepository prescriptionRepository;

    public Prescription ifFoundByIdReturnElseThrow(String id) {
        Objects.requireNonNull(id);
        return prescriptionRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Prescription not found with id: [%s]", id)));
    }

    public void validateCreate(PrescriptionDto dto) {
        if (dto == null
            || StringUtils.isBlank(dto.getPatient())
            || StringUtils.isBlank(dto.getDoctor())) {
            throw new UserInformException("Patient and doctor names are required");
        }
    }

    public void validateReview(PrescriptionReviewDto dto, Prescription entity) {
        String outcome = dto.getOutcome();
        if (StringUtils.isBlank(outcome)
            || (!"Reviewed".equals(outcome)
                && !"On hold".equals(outcome)
                && !"Pending review".equals(outcome))) {
            throw new UserInformException(
                "Review outcome must be Reviewed, On hold, or Pending review"
            );
        }
        if ("Reviewed".equals(outcome) && !entity.allChecksPassed()) {
            throw new UserInformException("All 4 verification checks must pass before marking Reviewed");
        }
    }

    public void validateDispense(Prescription entity, boolean rxVerificationRequired) {
        if (!"Reviewed".equals(entity.getStatus())) {
            throw new UserInformException("Cannot dispense: prescription must be Reviewed first");
        }
        if (rxVerificationRequired && !entity.allChecksPassed()) {
            throw new UserInformException("Cannot dispense: prescription has not completed all clinical checks");
        }
    }

    /** @deprecated Prefer {@link #validateDispense(Prescription, boolean)} */
    public void validateDispense(Prescription entity) {
        validateDispense(entity, true);
    }

    public String requireReviewId(PrescriptionReviewDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getId())) {
            throw new UserInformException("Prescription id is required");
        }
        return dto.getId().trim();
    }

    public String requireDispenseId(PrescriptionDispenseDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getId())) {
            throw new UserInformException("Prescription id is required");
        }
        return dto.getId().trim();
    }
}