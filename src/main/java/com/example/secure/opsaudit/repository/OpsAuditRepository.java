package com.example.secure.opsaudit.repository;

import com.example.secure.opsaudit.entity.OpsAuditLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OpsAuditRepository extends JpaRepository<OpsAuditLog, Long>, QuerydslPredicateExecutor<OpsAuditLog> {

    List<OpsAuditLog> findAllByOrderByOccurredAtDesc();
}