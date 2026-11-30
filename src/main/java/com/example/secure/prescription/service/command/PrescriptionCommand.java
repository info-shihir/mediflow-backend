package com.example.secure.prescription.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.prescription.entity.Prescription;
import com.example.secure.prescription.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrescriptionCommand {

    private final CurrentUserProvider currentUserProvider;
    private final PrescriptionRepository prescriptionRepository;

    public Prescription saveAndReturn(Prescription prescription) {
        setAuditable(prescription);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(prescription.getCreatedBy())) {
            prescription.setCreatedBy(user.getUsername());
        }
        prescription.setLastModifiedBy(user.getUsername());
        prescriptionRepository.save(prescription);
        return prescription;
    }

    public Prescription updateAndReturn(Prescription prescription) {
        setAuditable(prescription);
        prescription.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        prescriptionRepository.save(prescription);
        return prescription;
    }

    public void setAuditable(Prescription prescription) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        prescription.setUserBranchId(user.getBranchId());
        prescription.setUserCompanyId(user.getCompanyId());
        prescription.setUserBuildingId(user.getBuildingId());
    }
}