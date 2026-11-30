package com.example.secure.order.service.query;

import com.example.secure.order.dto.OrderSearchDto;
import com.example.secure.order.entity.Order;
import com.example.secure.order.entity.QOrder;
import com.example.secure.order.service.predicate.OrderPredicate;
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
public class OrderQueryService {

    private final EntityManager entityManager;

    public Page<Order> searchPage(OrderSearchDto searchDto, String ownerFilter) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QOrder q = QOrder.order;
        JPAQuery<Order> query = new JPAQuery<Order>(entityManager)
            .from(q)
            .where(OrderPredicate.search(searchDto, ownerFilter))
            .orderBy(q.createdAt.desc(), q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Order> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }
}