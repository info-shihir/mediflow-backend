package com.example.secure.order.service.predicate;

import com.example.secure.order.dto.OrderSearchDto;
import com.example.secure.order.entity.QOrder;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class OrderPredicate {

    private static final QOrder q = QOrder.order;

    private OrderPredicate() {}

    public static Predicate search(OrderSearchDto searchDto, String ownerFilter) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(ownerFilter)) {
            builder.and(q.owner.eq(ownerFilter));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (StringUtils.isNotBlank(searchDto.getOwner())) {
            builder.and(q.owner.eq(searchDto.getOwner().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getTitle())) {
            builder.and(q.title.containsIgnoreCase(searchDto.getTitle().trim()));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(q.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(q.title.containsIgnoreCase(term));
            or.or(q.owner.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}