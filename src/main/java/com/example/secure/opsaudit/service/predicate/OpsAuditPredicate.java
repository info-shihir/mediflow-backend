package com.example.secure.opsaudit.service.predicate;

import com.example.secure.opsaudit.dto.OpsAuditSearchDto;
import com.example.secure.opsaudit.entity.QOpsAuditLog;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class OpsAuditPredicate {

    private static final QOpsAuditLog q = QOpsAuditLog.opsAuditLog;

    private OpsAuditPredicate() {}

    public static Predicate search(OpsAuditSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getUsername())) {
            builder.and(q.username.containsIgnoreCase(searchDto.getUsername().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getEvent())) {
            builder.and(q.event.equalsIgnoreCase(searchDto.getEvent().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getEntity())) {
            builder.and(q.entity.containsIgnoreCase(searchDto.getEntity().trim()));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(q.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(q.username.containsIgnoreCase(term));
            or.or(q.event.containsIgnoreCase(term));
            or.or(q.entity.containsIgnoreCase(term));
            or.or(q.details.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}