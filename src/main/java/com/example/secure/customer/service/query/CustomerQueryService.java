package com.example.secure.customer.service.query;

import com.example.secure.customer.dto.CustomerSearchDto;
import com.example.secure.customer.entity.Customer;
import com.example.secure.customer.entity.QCustomer;
import com.example.secure.customer.service.predicate.CustomerPredicate;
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
public class CustomerQueryService {

    private final EntityManager entityManager;

    public Page<Customer> searchPage(CustomerSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QCustomer q = QCustomer.customer;
        JPAQuery<Customer> query = new JPAQuery<Customer>(entityManager)
            .from(q)
            .where(CustomerPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Customer> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<Customer> searchList(CustomerSearchDto searchDto) {
        QCustomer q = QCustomer.customer;
        return new JPAQuery<Customer>(entityManager)
            .from(q)
            .where(CustomerPredicate.search(searchDto))
            .orderBy(q.fullName.asc())
            .limit(2000)
            .fetch();
    }

    public List<Customer> searchTerm(CustomerSearchDto searchDto) {
        QCustomer q = QCustomer.customer;
        return new JPAQuery<Customer>(entityManager)
            .from(q)
            .where(CustomerPredicate.search(searchDto))
            .orderBy(q.fullName.asc())
            .limit(50)
            .fetch();
    }
}
