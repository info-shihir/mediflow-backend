package com.example.secure.purchase.service;

import com.example.secure.common.audit.AuditActorResolver;
import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.service.command.BatchCommand;
import com.example.secure.inventory.service.query.BatchQueryService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.purchase.dto.PurchaseLineDto;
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
import java.time.LocalDate;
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
    private final BatchQueryService batchQueryService;
    private final BatchCommand batchCommand;
    private final AuditActorResolver auditActorResolver;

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
            auditActorResolver.username(),
            auditActorResolver.role(),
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
        if ("Received".equals(po.getStatus())) {
            throw new UserInformException("Purchase order already marked received");
        }

        List<PurchaseLineDto> lines = purchaseOrderMapper.deserializeLines(po.getLinesJson());
        if (lines.isEmpty()) {
            throw new UserInformException("Purchase order has no lines to receive into inventory");
        }

        String branch = StringUtils.isNotBlank(po.getBranch()) ? po.getBranch() : "Dhanmondi";
        for (PurchaseLineDto line : lines) {
            applyReceivedLine(po, branch, line);
        }

        po.setStatus("Received");
        po = purchaseOrderCommand.updateAndReturn(po);

        opsAuditService.log(
            auditActorResolver.username(),
            auditActorResolver.role(),
            "Purchasing",
            po.getId(),
            "Received stock from " + po.getSupplier() + " at " + branch
        );

        return purchaseOrderMapper.toResponse(po);
    }

    private void applyReceivedLine(PurchaseOrder po, String branch, PurchaseLineDto line) {
        if (line == null || StringUtils.isBlank(line.getSku()) || line.getQty() <= 0) {
            throw new UserInformException("Each purchase line requires a SKU and quantity greater than zero");
        }
        String sku = line.getSku().trim();
        int qty = line.getQty();
        BigDecimal cost = line.getCost() != null ? line.getCost().max(BigDecimal.ZERO) : BigDecimal.ZERO;

        var existingAtBranch = batchQueryService.findFirstBySkuAndBranch(sku, branch);
        if (existingAtBranch.isPresent()) {
            Batch batch = existingAtBranch.get();
            batchCommand.updateStock(batch, batch.getStock() + qty);
            if (cost.compareTo(BigDecimal.ZERO) > 0) {
                batch.setCost(cost);
                batchCommand.updateAndReturn(batch);
            }
            return;
        }

        Batch template = batchQueryService.findFirstBySku(sku).orElse(null);
        String medicine = StringUtils.isNotBlank(line.getName())
            ? line.getName().trim()
            : (template != null ? template.getMedicine() : sku);
        String supplier = StringUtils.isNotBlank(line.getSupplier())
            ? line.getSupplier().trim()
            : (StringUtils.isNotBlank(po.getSupplier()) ? po.getSupplier() : "MedSupply Ltd.");
        String batchNo = "RCV-" + po.getId() + "-" + sku;
        // Keep lot numbers reasonably short for unique index + UI
        if (batchNo.length() > 40) {
            batchNo = ("RCV-" + po.getId() + "-" + Math.abs(sku.hashCode())).substring(0, Math.min(40, ("RCV-" + po.getId() + "-" + Math.abs(sku.hashCode())).length()));
        }

        Batch created = Batch.builder()
            .id(sequences.nextBatchId())
            .medicine(medicine)
            .generic(template != null ? template.getGeneric() : "")
            .sku(sku)
            .barcode(template != null ? template.getBarcode() : "")
            .batchNo(batchNo)
            .branch(branch)
            .expiry(template != null && template.getExpiry() != null
                ? template.getExpiry().plusYears(1)
                : LocalDate.now().plusYears(2))
            .stock(qty)
            .reorderPoint(template != null ? template.getReorderPoint() : 20)
            .price(template != null && template.getPrice() != null
                ? template.getPrice()
                : cost.multiply(BigDecimal.valueOf(1.25)))
            .cost(cost)
            .category(template != null ? template.getCategory() : "General")
            .supplier(supplier)
            .emoji(template != null ? template.getEmoji() : "💊")
            .build();
        created.setEnabled(true);
        batchCommand.saveAndReturn(created);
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

}
