package com.example.secure.opsaudit.service.query;

import com.example.secure.opsaudit.dto.OpsAuditSearchDto;
import com.example.secure.opsaudit.entity.OpsAuditLog;
import com.example.secure.opsaudit.entity.QOpsAuditLog;
import com.example.secure.opsaudit.service.predicate.OpsAuditPredicate;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OpsAuditQueryService {

    private final EntityManager entityManager;

    public Page<OpsAuditLog> searchPage(OpsAuditSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QOpsAuditLog q = QOpsAuditLog.opsAuditLog;
        JPAQuery<OpsAuditLog> query = new JPAQuery<OpsAuditLog>(entityManager)
            .from(q)
            .where(OpsAuditPredicate.search(searchDto))
            .orderBy(q.occurredAt.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<OpsAuditLog> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<OpsAuditLog> searchList(OpsAuditSearchDto searchDto) {
        QOpsAuditLog q = QOpsAuditLog.opsAuditLog;
        return new JPAQuery<OpsAuditLog>(entityManager)
            .from(q)
            .where(OpsAuditPredicate.search(searchDto))
            .orderBy(q.occurredAt.desc())
            .limit(2000)
            .fetch();
    }
}