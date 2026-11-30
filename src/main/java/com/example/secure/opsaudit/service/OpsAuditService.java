package com.example.secure.opsaudit.service;

import com.example.secure.opsaudit.entity.OpsAuditLog;
import com.example.secure.opsaudit.repository.OpsAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OpsAuditService {

    private final OpsAuditRepository repository;

    public void log(String username, String roleLabel, String event, String entity, String details) {
        repository.save(new OpsAuditLog(username, roleLabel, event, entity, details));
    }
}