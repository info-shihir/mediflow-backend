package com.example.secure.pos.service.query;

import com.example.secure.pos.dto.SaleSearchDto;
import com.example.secure.pos.entity.QSale;
import com.example.secure.pos.entity.Sale;
import com.example.secure.pos.service.predicate.SalePredicate;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
public class SaleQueryService {

    private final EntityManager entityManager;

    public Page<Sale> searchPage(SaleSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QSale qSale = QSale.sale;
        JPAQuery<Sale> query = new JPAQuery<Sale>(entityManager)
            .from(qSale)
            .where(SalePredicate.search(searchDto))
            .orderBy(qSale.saleDate.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Sale> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<Sale> searchList(SaleSearchDto searchDto) {
        QSale qSale = QSale.sale;
        return new JPAQuery<Sale>(entityManager)
            .from(qSale)
            .where(SalePredicate.search(searchDto))
            .orderBy(qSale.saleDate.desc())
            .limit(2000)
            .fetch();
    }

    public List<Sale> searchTerm(SaleSearchDto searchDto) {
        QSale qSale = QSale.sale;
        return new JPAQuery<Sale>(entityManager)
            .from(qSale)
            .where(SalePredicate.search(searchDto))
            .orderBy(qSale.saleDate.desc())
            .limit(50)
            .fetch();
    }

    public BigDecimal revenueTotal() {
        return revenueTotalForToday();
    }

    public BigDecimal revenueTotalForToday() {
        ZoneId zone = ZoneId.systemDefault();
        Instant start = LocalDate.now(zone).atStartOfDay(zone).toInstant();
        Instant end = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant();
        QSale qSale = QSale.sale;
        NumberExpression<BigDecimal> total = qSale.total;
        BigDecimal sum = new JPAQuery<BigDecimal>(entityManager)
            .select(total.sum())
            .from(qSale)
            .where(qSale.saleDate.goe(start), qSale.saleDate.lt(end))
            .fetchOne();
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public long saleCount() {
        return saleCountForToday();
    }

    public long saleCountForToday() {
        ZoneId zone = ZoneId.systemDefault();
        Instant start = LocalDate.now(zone).atStartOfDay(zone).toInstant();
        Instant end = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant();
        QSale qSale = QSale.sale;
        Long count = new JPAQuery<Long>(entityManager)
            .select(qSale.count())
            .from(qSale)
            .where(qSale.saleDate.goe(start), qSale.saleDate.lt(end))
            .fetchOne();
        return count != null ? count : 0L;
    }
}