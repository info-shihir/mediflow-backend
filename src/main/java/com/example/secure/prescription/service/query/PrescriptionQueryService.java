package com.example.secure.prescription.service.query;

import com.example.secure.prescription.dto.PrescriptionSearchDto;
import com.example.secure.prescription.entity.Prescription;
import com.example.secure.prescription.entity.QPrescription;
import com.example.secure.prescription.service.predicate.PrescriptionPredicate;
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
public class PrescriptionQueryService {

    private final EntityManager entityManager;

    public Page<Prescription> searchPage(PrescriptionSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QPrescription q = QPrescription.prescription;
        JPAQuery<Prescription> query = new JPAQuery<Prescription>(entityManager)
            .from(q)
            .where(PrescriptionPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Prescription> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<Prescription> searchList(PrescriptionSearchDto searchDto) {
        QPrescription q = QPrescription.prescription;
        return new JPAQuery<Prescription>(entityManager)
            .from(q)
            .where(PrescriptionPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(2000)
            .fetch();
    }

    public List<Prescription> searchTerm(PrescriptionSearchDto searchDto) {
        QPrescription q = QPrescription.prescription;
        return new JPAQuery<Prescription>(entityManager)
            .from(q)
            .where(PrescriptionPredicate.search(searchDto))
            .orderBy(q.id.desc())
            .limit(50)
            .fetch();
    }

    public List<Prescription> findNeedingReview() {
        QPrescription q = QPrescription.prescription;
        return new JPAQuery<Prescription>(entityManager)
            .from(q)
            .where(q.status.in("Pending review", "On hold"))
            .orderBy(q.id.desc())
            .fetch();
    }
}