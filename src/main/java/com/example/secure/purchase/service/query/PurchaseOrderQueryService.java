package com.example.secure.purchase.service.query;

import com.example.secure.purchase.dto.PurchaseOrderSearchDto;
import com.example.secure.purchase.entity.PurchaseOrder;
import com.example.secure.purchase.entity.QPurchaseOrder;
import com.example.secure.purchase.service.predicate.PurchaseOrderPredicate;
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
public class PurchaseOrderQueryService {

    private final EntityManager entityManager;

    public Page<PurchaseOrder> searchPage(PurchaseOrderSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QPurchaseOrder q = QPurchaseOrder.purchaseOrder;
        JPAQuery<PurchaseOrder> query = new JPAQuery<PurchaseOrder>(entityManager)
            .from(q)
            .where(PurchaseOrderPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<PurchaseOrder> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<PurchaseOrder> searchList(PurchaseOrderSearchDto searchDto) {
        QPurchaseOrder q = QPurchaseOrder.purchaseOrder;
        return new JPAQuery<PurchaseOrder>(entityManager)
            .from(q)
            .where(PurchaseOrderPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(2000)
            .fetch();
    }

    public List<PurchaseOrder> searchTerm(PurchaseOrderSearchDto searchDto) {
        QPurchaseOrder q = QPurchaseOrder.purchaseOrder;
        return new JPAQuery<PurchaseOrder>(entityManager)
            .from(q)
            .where(PurchaseOrderPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(50)
            .fetch();
    }
}