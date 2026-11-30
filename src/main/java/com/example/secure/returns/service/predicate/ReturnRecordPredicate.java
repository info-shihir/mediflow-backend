package com.example.secure.returns.service.predicate;

import com.example.secure.returns.dto.ReturnRecordSearchDto;
import com.example.secure.returns.entity.QReturnRecord;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class ReturnRecordPredicate {

    private static final QReturnRecord q = QReturnRecord.returnRecord;

    private ReturnRecordPredicate() {}

    public static Predicate search(ReturnRecordSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getCustomer())) {
            builder.and(q.customer.containsIgnoreCase(searchDto.getCustomer().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getStatus())) {
            builder.and(q.status.equalsIgnoreCase(searchDto.getStatus().trim()));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(q.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(q.id.containsIgnoreCase(term));
            or.or(q.customer.containsIgnoreCase(term));
            or.or(q.item.containsIgnoreCase(term));
            or.or(q.saleRef.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}