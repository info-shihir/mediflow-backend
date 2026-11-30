package com.example.secure.inventory.service;

import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.inventory.dto.BatchDto;
import com.example.secure.inventory.dto.BatchSearchDto;
import com.example.secure.inventory.dto.response.BatchResponse;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.service.command.BatchCommand;
import com.example.secure.inventory.service.mapper.BatchMapper;
import com.example.secure.inventory.service.query.BatchQueryService;
import com.example.secure.inventory.service.validator.BatchValidatorService;
import com.example.secure.opsaudit.service.OpsAuditService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BatchService {

    private static final String DEFAULT_BRANCH = "Dhanmondi";
    private static final String DEFAULT_CATEGORY = "General";
    private static final String DEFAULT_SUPPLIER = "MedSupply Ltd.";
    private static final String DEFAULT_EMOJI = "💊";

    private final BatchValidatorService batchValidatorService;
    private final BatchMapper batchMapper;
    private final BatchCommand batchCommand;
    private final BatchQueryService batchQueryService;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;

    @Transactional
    public BatchResponse save(BatchDto dto) {
        batchValidatorService.validateCreate(dto);
        Batch entity = batchMapper.toEntity(dto);
        entity.setId(sequences.nextBatchId());
        applyCreateDefaults(entity, dto);
        entity = batchCommand.saveAndReturn(entity);

        String username = auditUsername(dto.getUser());
        String role = auditRole(dto.getRole());
        opsAuditService.log(username, role, "Inventory", "Batch " + entity.getBatchNo(),
            "Added " + entity.getMedicine() + " (" + entity.getStock() + " units at " + entity.getBranch() + ")");

        return batchMapper.toResponse(entity);
    }

    @Transactional
    public BatchResponse update(BatchDto dto) {
        Objects.requireNonNull(dto.getId());
        Batch entity = batchValidatorService.ifFoundByIdReturnElseThrow(dto.getId());
        mergeUpdate(dto, entity);
        entity = batchCommand.updateAndReturn(entity);

        String username = auditUsername(dto.getUser());
        String role = auditRole(dto.getRole());
        opsAuditService.log(username, role, "Inventory", "Batch " + entity.getBatchNo(),
            "Updated inventory parameters (Stock: " + entity.getStock() + ", Price: ৳" + entity.getPrice() + ")");

        return batchMapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        Batch entity = batchValidatorService.ifFoundByIdReturnElseThrow(id);
        batchCommand.delete(entity);
    }

    @Transactional(readOnly = true)
    public Batch require(Long id) {
        return batchValidatorService.ifFoundByIdReturnElseThrow(id);
    }

    @Transactional(readOnly = true)
    public Page<BatchResponse> searchPage(BatchSearchDto searchDto) {
        Page<Batch> page = batchQueryService.searchPage(searchDto);
        List<BatchResponse> content = page.getContent().stream()
            .map(batchMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> searchList(BatchSearchDto searchDto) {
        return batchQueryService.searchList(searchDto).stream()
            .map(batchMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> searchTerm(BatchSearchDto searchDto) {
        return batchQueryService.searchTerm(searchDto).stream()
            .map(batchMapper::toResponse)
            .collect(Collectors.toList());
    }

    private void applyCreateDefaults(Batch entity, BatchDto dto) {
        entity.setMedicine(dto.getMedicine().trim());
        entity.setGeneric(trimOrEmpty(dto.getGeneric()));
        entity.setSku(dto.getSku().trim());
        entity.setBarcode(trimOrEmpty(dto.getBarcode()));
        entity.setBatchNo(dto.getBatch().trim());
        entity.setBranch(StringUtils.isNotBlank(dto.getBranch()) ? dto.getBranch().trim() : DEFAULT_BRANCH);
        entity.setExpiry(parseDate(dto.getExpiry(), LocalDate.of(2028, 1, 1)));
        entity.setStock(Math.max(0, dto.getStock() != null ? dto.getStock() : 0));
        entity.setReorderPoint(Math.max(0, dto.getReorder() != null ? dto.getReorder() : 20));
        entity.setPrice(nonNegative(dto.getPrice()));
        entity.setCost(nonNegative(dto.getCost()));
        entity.setCategory(StringUtils.isNotBlank(dto.getCategory()) ? dto.getCategory() : DEFAULT_CATEGORY);
        entity.setSupplier(StringUtils.isNotBlank(dto.getSupplier()) ? dto.getSupplier() : DEFAULT_SUPPLIER);
        entity.setEmoji(StringUtils.isNotBlank(dto.getEmoji()) ? dto.getEmoji() : DEFAULT_EMOJI);
        if (dto.getEnabled() != null) {
            entity.setEnabled(dto.getEnabled());
        }
    }

    private void mergeUpdate(BatchDto dto, Batch entity) {
        if (StringUtils.isNotBlank(dto.getBranch())) {
            entity.setBranch(dto.getBranch().trim());
        }
        if (dto.getStock() != null) {
            entity.setStock(Math.max(0, dto.getStock()));
        }
        if (dto.getReorder() != null) {
            entity.setReorderPoint(Math.max(0, dto.getReorder()));
        }
        if (dto.getPrice() != null) {
            entity.setPrice(nonNegative(dto.getPrice()));
        }
        if (dto.getCost() != null) {
            entity.setCost(nonNegative(dto.getCost()));
        }
        if (StringUtils.isNotBlank(dto.getExpiry())) {
            entity.setExpiry(LocalDate.parse(dto.getExpiry().trim()));
        }
        if (dto.getEnabled() != null) {
            entity.setEnabled(dto.getEnabled());
        }
        BeanUtils.copyProperties(dto, entity,
            "id", "batch", "reorder", "expiry", "user", "role",
            "medicine", "generic", "sku", "barcode", "category", "supplier", "emoji");
        if (StringUtils.isNotBlank(dto.getBatch())) {
            entity.setBatchNo(dto.getBatch().trim());
        }
    }

    private static BigDecimal nonNegative(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.max(BigDecimal.ZERO);
    }

    private static String trimOrEmpty(String value) {
        return value != null ? value.trim() : "";
    }

    private static LocalDate parseDate(String value, LocalDate fallback) {
        if (StringUtils.isBlank(value)) {
            return fallback;
        }
        return LocalDate.parse(value.trim());
    }

    private static String auditUsername(String user) {
        return StringUtils.isNotBlank(user) ? user.trim() : "Alex Smith";
    }

    private static String auditRole(String role) {
        return StringUtils.isNotBlank(role) ? role.trim() : "Administrator";
    }
}