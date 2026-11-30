package com.example.secure.transfer.service.query;

import com.example.secure.transfer.dto.StockTransferSearchDto;
import com.example.secure.transfer.entity.QStockTransfer;
import com.example.secure.transfer.entity.StockTransfer;
import com.example.secure.transfer.service.predicate.StockTransferPredicate;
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
public class StockTransferQueryService {

    private final EntityManager entityManager;

    public Page<StockTransfer> searchPage(StockTransferSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QStockTransfer q = QStockTransfer.stockTransfer;
        JPAQuery<StockTransfer> query = new JPAQuery<StockTransfer>(entityManager)
            .from(q)
            .where(StockTransferPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<StockTransfer> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<StockTransfer> searchList(StockTransferSearchDto searchDto) {
        QStockTransfer q = QStockTransfer.stockTransfer;
        return new JPAQuery<StockTransfer>(entityManager)
            .from(q)
            .where(StockTransferPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(2000)
            .fetch();
    }

    public List<StockTransfer> searchTerm(StockTransferSearchDto searchDto) {
        QStockTransfer q = QStockTransfer.stockTransfer;
        return new JPAQuery<StockTransfer>(entityManager)
            .from(q)
            .where(StockTransferPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(50)
            .fetch();
    }
}