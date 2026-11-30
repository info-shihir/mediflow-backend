package com.example.secure.employee.service.predicate;

import com.example.secure.employee.dto.EmployeeSearchDto;
import com.example.secure.employee.entity.QEmployee;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

public final class EmployeePredicate {

    private static final QEmployee q = QEmployee.employee;

    private EmployeePredicate() {}

    public static Predicate search(EmployeeSearchDto searchDto) {
        BooleanBuilder builder = new BooleanBuilder();

        if (ObjectUtils.isNotEmpty(searchDto.getId())) {
            builder.and(q.id.eq(searchDto.getId()));
        }
        if (CollectionUtils.isNotEmpty(searchDto.getIdList())) {
            builder.and(q.id.in(searchDto.getIdList()));
        }
        if (StringUtils.isNotBlank(searchDto.getEmployeeCode())) {
            builder.and(q.employeeCode.containsIgnoreCase(searchDto.getEmployeeCode().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getFullName())) {
            builder.and(q.fullName.containsIgnoreCase(searchDto.getFullName().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getBranch())) {
            builder.and(q.branch.equalsIgnoreCase(searchDto.getBranch().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getStatus())) {
            builder.and(q.status.equalsIgnoreCase(searchDto.getStatus().trim()));
        }
        if (StringUtils.isNotBlank(searchDto.getDesignation())) {
            builder.and(q.designation.containsIgnoreCase(searchDto.getDesignation().trim()));
        }
        if (ObjectUtils.isNotEmpty(searchDto.getEnabled())) {
            builder.and(q.enabled.eq(searchDto.getEnabled()));
        }
        if (StringUtils.isNotBlank(searchDto.getSearchTerm())) {
            String term = searchDto.getSearchTerm().trim();
            BooleanBuilder or = new BooleanBuilder();
            or.or(q.employeeCode.containsIgnoreCase(term));
            or.or(q.fullName.containsIgnoreCase(term));
            or.or(q.email.containsIgnoreCase(term));
            or.or(q.phone.containsIgnoreCase(term));
            or.or(q.designation.containsIgnoreCase(term));
            or.or(q.branch.containsIgnoreCase(term));
            or.or(q.linkedUsername.containsIgnoreCase(term));
            builder.and(or);
        }
        return builder;
    }
}
