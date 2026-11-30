package com.example.secure.inventory.service.predicate;

import com.example.secure.inventory.dto.BatchSearchDto;
import com.example.secure.inventory.entity.QBatch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import java.time.LocalDate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class BatchPredicate {

    private static final QBatch qBatch = QBatch.batch;

    private BatchPredicate() {}

    public static Predicate search(BatchSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (ObjectUtils.isNotEmpty(searchDto.getId())) {
            builder.and(qBatch.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(qBatch.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getSku())) {
            builder.and(qBatch.sku.equalsIgnoreCase(searchDto.getSku().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getBranch())) {
            builder.and(qBatch.branch.equalsIgnoreCase(searchDto.getBranch().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getMedicine())) {
            String term = searchDto.getMedicine().trim();
            BooleanBuilder med = new BooleanBuilder();
            med.or(qBatch.medicine.containsIgnoreCase(term));
            med.or(qBatch.generic.containsIgnoreCase(term));
            builder.and(med);
        }
        if (StringUtils.isNotBlank(searchDto.getCategory())) {
            builder.and(qBatch.category.equalsIgnoreCase(searchDto.getCategory().trim()));
        }
        if (Boolean.TRUE.equals(searchDto.getLowStockOnly())) {
            builder.and(qBatch.stock.loe(qBatch.reorderPoint));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getNearExpiryDays())) {
            LocalDate onOrBefore = LocalDate.now().plusDays(Math.max(0, searchDto.getNearExpiryDays()));
            builder.and(qBatch.expiry.loe(onOrBefore));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(qBatch.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(qBatch.medicine.containsIgnoreCase(term));
            or.or(qBatch.generic.containsIgnoreCase(term));
            or.or(qBatch.sku.containsIgnoreCase(term));
            or.or(qBatch.barcode.containsIgnoreCase(term));
            or.or(qBatch.batchNo.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}