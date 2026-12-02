package com.example.secure.customer.service.predicate;

import com.example.secure.customer.dto.CustomerSearchDto;
import com.example.secure.customer.entity.QCustomer;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class CustomerPredicate {

    private static final QCustomer q = QCustomer.customer;

    private CustomerPredicate() {}

    public static Predicate search(CustomerSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (ObjectUtils.isNotEmpty(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getCustomerCode())) {
            builder.and(q.customerCode.containsIgnoreCase(searchDto.getCustomerCode().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getFullName())) {
            builder.and(q.fullName.containsIgnoreCase(searchDto.getFullName().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getPhone())) {
            builder.and(q.phone.containsIgnoreCase(searchDto.getPhone().trim()));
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
            or.or(q.customerCode.containsIgnoreCase(term));
            or.or(q.fullName.containsIgnoreCase(term));
            or.or(q.phone.containsIgnoreCase(term));
            or.or(q.email.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}
