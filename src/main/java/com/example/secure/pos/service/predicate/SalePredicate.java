package com.example.secure.pos.service.predicate;

import com.example.secure.pos.dto.SaleSearchDto;
import com.example.secure.pos.entity.QSale;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class SalePredicate {

    private static final QSale qSale = QSale.sale;

    private SalePredicate() {}

    public static Predicate search(SaleSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getId())) {
            builder.and(qSale.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(qSale.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getCustomer())) {
            builder.and(qSale.customer.containsIgnoreCase(searchDto.getCustomer().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getPayment())) {
            builder.and(qSale.payment.equalsIgnoreCase(searchDto.getPayment().trim()));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(qSale.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(qSale.id.containsIgnoreCase(term));
            or.or(qSale.customer.containsIgnoreCase(term));
            or.or(qSale.payment.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}