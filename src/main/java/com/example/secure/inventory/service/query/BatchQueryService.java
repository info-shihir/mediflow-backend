package com.example.secure.inventory.service.query;

import com.example.secure.inventory.dto.BatchSearchDto;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.entity.QBatch;
import com.example.secure.inventory.repository.BatchRepository;
import com.example.secure.inventory.service.predicate.BatchPredicate;
import com.example.secure.pharmacysetting.service.PharmacySettingService;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
public class BatchQueryService {

    private final EntityManager entityManager;
    private final PharmacySettingService pharmacySettingService;
    private final BatchRepository batchRepository;

    public Optional<Batch> findById(Long id) {
        return batchRepository.findById(id);
    }

    public Page<Batch> searchPage(BatchSearchDto searchDto) {
        Pageable pageable = PageRequest.of(searchDto.getPage(), searchDto.getSize());
        QBatch qBatch = QBatch.batch;
        JPAQuery<Batch> query = new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(BatchPredicate.search(searchDto))
            .orderBy(qBatch.expiry.asc(), qBatch.id.asc())
            .limit(pageable.getPageSize())
            .offset(pageable.getOffset());
        List<Batch> content = query.fetch();
        long total = query.fetchCount();
        return new PageImpl<>(content, pageable, total);
    }

    public List<Batch> searchList(BatchSearchDto searchDto) {
        QBatch qBatch = QBatch.batch;
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(BatchPredicate.search(searchDto))
            .orderBy(qBatch.expiry.asc(), qBatch.id.asc())
            .limit(2000)
            .fetch();
    }

    public List<Batch> searchTerm(BatchSearchDto searchDto) {
        QBatch qBatch = QBatch.batch;
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(BatchPredicate.search(searchDto))
            .orderBy(qBatch.expiry.asc(), qBatch.id.asc())
            .limit(50)
            .fetch();
    }

    public List<Batch> findAllOrdered() {
        QBatch qBatch = QBatch.batch;
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .orderBy(qBatch.id.asc())
            .fetch();
    }

    public List<Batch> findAvailableBySkuFefo(String sku) {
        return findAvailableBySkuFefo(sku, null);
    }

    public List<Batch> findAvailableBySkuFefo(String sku, String branch) {
        QBatch qBatch = QBatch.batch;
        BooleanBuilder where = new BooleanBuilder()
            .and(qBatch.sku.eq(sku))
            .and(qBatch.stock.gt(0))
            .and(qBatch.enabled.isTrue())
            .and(qBatch.expiry.goe(LocalDate.now()));
        if (branch != null && !branch.isBlank()) {
            where.and(qBatch.branch.eq(branch.trim()));
        }
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(where)
            .orderBy(qBatch.expiry.asc(), qBatch.id.asc())
            .fetch();
    }

    public Optional<Batch> findBySkuAndBatchNoAndBranch(String sku, String batchNo, String branch) {
        QBatch qBatch = QBatch.batch;
        Batch one = new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(
                qBatch.sku.eq(sku),
                qBatch.batchNo.eq(batchNo),
                qBatch.branch.eq(branch)
            )
            .orderBy(qBatch.id.asc())
            .fetchFirst();
        return Optional.ofNullable(one);
    }

    public Optional<Batch> findFirstBySkuAndBranch(String sku, String branch) {
        QBatch qBatch = QBatch.batch;
        Batch one = new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(qBatch.sku.eq(sku), qBatch.branch.eq(branch))
            .orderBy(qBatch.id.asc())
            .fetchFirst();
        return Optional.ofNullable(one);
    }

    public Optional<Batch> findFirstBySku(String sku) {
        QBatch qBatch = QBatch.batch;
        Batch one = new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(qBatch.sku.eq(sku))
            .orderBy(qBatch.id.asc())
            .fetchFirst();
        return Optional.ofNullable(one);
    }

    public List<Batch> findLowStock() {
        try {
            if (!pharmacySettingService.isLowStockAlertsEnabled()) {
                return Collections.emptyList();
            }
        } catch (RuntimeException ignored) {
            // settings not initialized — fall through and still compute
        }
        QBatch qBatch = QBatch.batch;
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(qBatch.stock.loe(qBatch.reorderPoint), qBatch.enabled.isTrue())
            .orderBy(qBatch.stock.asc(), qBatch.id.asc())
            .fetch();
    }

    public List<Batch> findNearExpiry(LocalDate onOrBefore) {
        try {
            if (!pharmacySettingService.isExpiryAlertsEnabled()) {
                return Collections.emptyList();
            }
        } catch (RuntimeException ignored) {
            // settings not initialized — fall through and still compute
        }
        QBatch qBatch = QBatch.batch;
        return new JPAQuery<Batch>(entityManager)
            .from(qBatch)
            .where(qBatch.expiry.loe(onOrBefore), qBatch.enabled.isTrue())
            .orderBy(qBatch.expiry.asc())
            .fetch();
    }
}