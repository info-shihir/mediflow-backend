package com.example.secure.transfer.service.predicate;

import com.example.secure.transfer.dto.StockTransferSearchDto;
import com.example.secure.transfer.entity.QStockTransfer;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class StockTransferPredicate {

    private static final QStockTransfer q = QStockTransfer.stockTransfer;

    private StockTransferPredicate() {}

    public static Predicate search(StockTransferSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getFrom())) {
            builder.and(q.fromBranch.equalsIgnoreCase(searchDto.getFrom().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getTo())) {
            builder.and(q.toBranch.equalsIgnoreCase(searchDto.getTo().trim()));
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
            or.or(q.medicine.containsIgnoreCase(term));
            or.or(q.fromBranch.containsIgnoreCase(term));
            or.or(q.toBranch.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}