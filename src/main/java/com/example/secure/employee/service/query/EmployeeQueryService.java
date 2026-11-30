package com.example.secure.employee.service.query;

import com.example.secure.employee.dto.EmployeeSearchDto;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.entity.QEmployee;
import com.example.secure.employee.service.predicate.EmployeePredicate;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeQueryService {

    private final EntityManager entityManager;

    public Page<Employee> searchPage(EmployeeSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QEmployee q = QEmployee.employee;
        JPAQuery<Employee> query = new JPAQuery<Employee>(entityManager)
            .from(q)
            .where(EmployeePredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Employee> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<Employee> searchList(EmployeeSearchDto searchDto) {
        QEmployee q = QEmployee.employee;
        return new JPAQuery<Employee>(entityManager)
            .from(q)
            .where(EmployeePredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(2000)
            .fetch();
    }

    public List<Employee> searchTerm(EmployeeSearchDto searchDto) {
        QEmployee q = QEmployee.employee;
        return new JPAQuery<Employee>(entityManager)
            .from(q)
            .where(EmployeePredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(50)
            .fetch();
    }
}
