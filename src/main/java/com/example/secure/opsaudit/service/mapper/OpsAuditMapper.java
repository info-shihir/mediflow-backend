package com.example.secure.opsaudit.service.mapper;

import com.example.secure.common.util.PharmacyFormats;
import com.example.secure.opsaudit.dto.response.OpsAuditResponse;
import com.example.secure.opsaudit.entity.OpsAuditLog;
import org.springframework.stereotype.Component;

@Component
public class OpsAuditMapper {

    public OpsAuditResponse toResponse(OpsAuditLog entity) {
        OpsAuditResponse response = new OpsAuditResponse();
        response.setTime(PharmacyFormats.auditTime(entity.getOccurredAt()));
        response.setUser(entity.getUsername());
        response.setRole(entity.getRoleLabel());
        response.setEvent(entity.getEvent());
        response.setEntity(entity.getEntity());
        response.setDetails(entity.getDetails());
        return response;
    }
}