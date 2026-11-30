package com.example.secure.purchase.service;

import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.purchase.dto.PurchaseOrderDto;
import com.example.secure.purchase.dto.PurchaseOrderSearchDto;
import com.example.secure.purchase.dto.PurchaseReceiveDto;
import com.example.secure.purchase.dto.response.PurchaseOrderResponse;
import com.example.secure.purchase.entity.PurchaseOrder;
import com.example.secure.purchase.service.command.PurchaseOrderCommand;
import com.example.secure.purchase.service.mapper.PurchaseOrderMapper;
import com.example.secure.purchase.service.query.PurchaseOrderQueryService;
import com.example.secure.purchase.service.validator.PurchaseOrderValidatorService;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PurchaseOrderValidatorService purchaseOrderValidatorService;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final PurchaseOrderCommand purchaseOrderCommand;
    private final PurchaseOrderQueryService purchaseOrderQueryService;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;

    @Transactional
    public PurchaseOrderResponse save(PurchaseOrderDto dto) {
        purchaseOrderValidatorService.validateCreate(dto);

        BigDecimal total = dto.getTotal() != null ? dto.getTotal().max(BigDecimal.ZERO) : BigDecimal.ZERO;
        PurchaseOrder entity = PurchaseOrder.builder()
            .id(sequences.nextPurchaseOrderId())
            .supplier(dto.getSupplier().trim())
            .branch(StringUtils.isNotBlank(dto.getBranch()) ? dto.getBranch().trim() : "Dhanmondi")
            .itemsCount(Math.max(1, dto.getItems() != null ? dto.getItems() : 1))
            .linesJson(purchaseOrderMapper.serializeLines(dto.getLines()))
            .total(total)
            .status("Draft")
            .build();
        entity = purchaseOrderCommand.saveAndReturn(entity);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Purchasing",
            entity.getId(),
            "Created draft PO for " + entity.getSupplier() + " (৳ " + String.format("%.2f", total) + ")"
        );

        return purchaseOrderMapper.toResponse(entity);
    }

    @Transactional
    public PurchaseOrderResponse receive(PurchaseReceiveDto dto) {
        String id = purchaseOrderValidatorService.requireReceiveId(dto);
        PurchaseOrder po = purchaseOrderValidatorService.ifFoundByIdReturnElseThrow(id);
        po.setStatus("Received");
        po = purchaseOrderCommand.updateAndReturn(po);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Purchasing",
            po.getId(),
            "Marked received from " + po.getSupplier()
        );

        return purchaseOrderMapper.toResponse(po);
    }

    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponse> searchPage(PurchaseOrderSearchDto searchDto) {
        Page<PurchaseOrder> page = purchaseOrderQueryService.searchPage(searchDto);
        List<PurchaseOrderResponse> content = page.getContent().stream()
            .map(purchaseOrderMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> searchList(PurchaseOrderSearchDto searchDto) {
        return purchaseOrderQueryService.searchList(searchDto).stream()
            .map(purchaseOrderMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponse> searchTerm(PurchaseOrderSearchDto searchDto) {
        return purchaseOrderQueryService.searchTerm(searchDto).stream()
            .map(purchaseOrderMapper::toResponse)
            .collect(Collectors.toList());
    }

    private static String auditUsername(String user) {
        return StringUtils.isNotBlank(user) ? user.trim() : "Alex Smith";
    }

    private static String auditRole(String role) {
        return StringUtils.isNotBlank(role) ? role.trim() : "Administrator";
    }
}