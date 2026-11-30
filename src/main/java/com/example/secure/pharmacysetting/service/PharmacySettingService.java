package com.example.secure.pharmacysetting.service;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.pharmacysetting.dto.PharmacySettingDto;
import com.example.secure.pharmacysetting.dto.response.PharmacySettingResponse;
import com.example.secure.pharmacysetting.entity.PharmacySetting;
import com.example.secure.pharmacysetting.repository.PharmacySettingRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PharmacySettingService {

    private final PharmacySettingRepository repository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public PharmacySettingResponse get() {
        return toResponse(requireSettings());
    }

    @Transactional(readOnly = true)
    public PharmacySetting requireCurrent() {
        return requireSettings();
    }

    @Transactional(readOnly = true)
    public boolean isLowStockAlertsEnabled() {
        return Boolean.TRUE.equals(requireSettings().getLowStockAlerts());
    }

    @Transactional(readOnly = true)
    public boolean isExpiryAlertsEnabled() {
        return Boolean.TRUE.equals(requireSettings().getExpiryAlerts());
    }

    @Transactional(readOnly = true)
    public boolean isRxVerificationRequired() {
        return Boolean.TRUE.equals(requireSettings().getRxVerificationRequired());
    }

    @Transactional
    public PharmacySettingResponse update(PharmacySettingDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getName())) {
            throw new UserInformException("Pharmacy name is required");
        }
        PharmacySetting entity = requireSettings();
        entity.setName(dto.getName().trim());
        entity.setPhone(blankToNull(dto.getPhone()));
        entity.setAddress(blankToNull(dto.getAddress()));
        entity.setCurrency(StringUtils.isNotBlank(dto.getCurrency()) ? dto.getCurrency().trim() : "BDT (৳)");
        entity.setLowStockAlerts(dto.getLowStockAlerts() == null || dto.getLowStockAlerts());
        entity.setExpiryAlerts(dto.getExpiryAlerts() == null || dto.getExpiryAlerts());
        entity.setRxVerificationRequired(
            dto.getRxVerificationRequired() == null || dto.getRxVerificationRequired()
        );
        var user = currentUserProvider.getCurrentUser();
        entity.setLastModifiedBy(user.getUsername());
        entity.setUserBranchId(user.getBranchId());
        entity.setUserCompanyId(user.getCompanyId());
        entity.setUserBuildingId(user.getBuildingId());
        return toResponse(repository.save(entity));
    }

    private PharmacySetting requireSettings() {
        return repository.findFirstByEnabledTrueOrderByIdAsc()
            .orElseThrow(() -> new UserInformException("Pharmacy settings not initialized"));
    }

    private PharmacySettingResponse toResponse(PharmacySetting entity) {
        PharmacySettingResponse response = new PharmacySettingResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setPhone(entity.getPhone());
        response.setAddress(entity.getAddress());
        response.setCurrency(entity.getCurrency());
        response.setLowStockAlerts(Boolean.TRUE.equals(entity.getLowStockAlerts()));
        response.setExpiryAlerts(Boolean.TRUE.equals(entity.getExpiryAlerts()));
        response.setRxVerificationRequired(Boolean.TRUE.equals(entity.getRxVerificationRequired()));
        return response;
    }

    private static String blankToNull(String value) {
        return StringUtils.isNotBlank(value) ? value.trim() : null;
    }
}
