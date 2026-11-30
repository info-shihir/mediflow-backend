package com.example.secure.returns.service.query;

import com.example.secure.returns.dto.ReturnRecordSearchDto;
import com.example.secure.returns.entity.QReturnRecord;
import com.example.secure.returns.entity.ReturnRecord;
import com.example.secure.returns.service.predicate.ReturnRecordPredicate;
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
public class ReturnRecordQueryService {

    private final EntityManager entityManager;

    public Page<ReturnRecord> searchPage(ReturnRecordSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QReturnRecord q = QReturnRecord.returnRecord;
        JPAQuery<ReturnRecord> query = new JPAQuery<ReturnRecord>(entityManager)
            .from(q)
            .where(ReturnRecordPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<ReturnRecord> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<ReturnRecord> searchList(ReturnRecordSearchDto searchDto) {
        QReturnRecord q = QReturnRecord.returnRecord;
        return new JPAQuery<ReturnRecord>(entityManager)
            .from(q)
            .where(ReturnRecordPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(2000)
            .fetch();
    }

    public List<ReturnRecord> searchTerm(ReturnRecordSearchDto searchDto) {
        QReturnRecord q = QReturnRecord.returnRecord;
        return new JPAQuery<ReturnRecord>(entityManager)
            .from(q)
            .where(ReturnRecordPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(50)
            .fetch();
    }
}