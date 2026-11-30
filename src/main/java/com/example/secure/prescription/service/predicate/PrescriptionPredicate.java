package com.example.secure.prescription.service.predicate;

import com.example.secure.prescription.dto.PrescriptionSearchDto;
import com.example.secure.prescription.entity.QPrescription;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class PrescriptionPredicate {

    private static final QPrescription q = QPrescription.prescription;

    private PrescriptionPredicate() {}

    public static Predicate search(PrescriptionSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (StringUtils.isNotBlank(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getPatient())) {
            builder.and(q.patient.containsIgnoreCase(searchDto.getPatient().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getDoctor())) {
            builder.and(q.doctor.containsIgnoreCase(searchDto.getDoctor().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getStatus())) {
            builder.and(q.status.equalsIgnoreCase(searchDto.getStatus().trim()));
        }
        if (Boolean.TRUE.equals(searchDto.getNeedingReviewOnly())) {
            builder.and(q.status.in("Pending review", "On hold"));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(q.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(q.id.containsIgnoreCase(term));
            or.or(q.patient.containsIgnoreCase(term));
            or.or(q.doctor.containsIgnoreCase(term));
            or.or(q.medicines.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}