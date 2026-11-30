package com.example.secure.purchase.service.predicate;

import com.example.secure.purchase.dto.PurchaseOrderSearchDto;
import com.example.secure.purchase.entity.QPurchaseOrder;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class PurchaseOrderPredicate {

    private static final QPurchaseOrder q = QPurchaseOrder.purchaseOrder;

    private PurchaseOrderPredicate() {}

    public static Predicate search(PurchaseOrderSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getSupplier())) {
            builder.and(q.supplier.containsIgnoreCase(searchDto.getSupplier().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getBranch())) {
            builder.and(q.branch.equalsIgnoreCase(searchDto.getBranch().trim()));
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
            or.or(q.supplier.containsIgnoreCase(term));
            or.or(q.branch.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}