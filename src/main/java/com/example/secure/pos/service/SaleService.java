package com.example.secure.pos.service;

import com.example.secure.common.audit.AuditActorResolver;
import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.common.util.PharmacyFormats;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.service.command.BatchCommand;
import com.example.secure.inventory.service.query.BatchQueryService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.pos.dto.SaleCartItemDto;
import com.example.secure.pos.dto.SaleDto;
import com.example.secure.pos.dto.SaleSearchDto;
import com.example.secure.pos.dto.response.SaleAllocResponse;
import com.example.secure.pos.dto.response.SaleItemResponse;
import com.example.secure.pos.dto.response.SaleResponse;
import com.example.secure.pos.entity.Sale;
import com.example.secure.pos.hold.service.PosStockHoldService;
import com.example.secure.pos.service.command.SaleCommand;
import com.example.secure.pos.service.mapper.SaleMapper;
import com.example.secure.pos.service.query.SaleQueryService;
import com.example.secure.pos.service.validator.SaleValidatorService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleValidatorService saleValidatorService;
    private final SaleMapper saleMapper;
    private final SaleCommand saleCommand;
    private final SaleQueryService saleQueryService;
    private final BatchQueryService batchQueryService;
    private final BatchCommand batchCommand;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;
    private final AuditActorResolver auditActorResolver;
    private final PosStockHoldService holdService;

    @Transactional
    public SaleResponse save(SaleDto dto) {
        saleValidatorService.validateCreate(dto);

        UUID holdToken = null;
        if (StringUtils.isNotBlank(dto.getHoldToken())) {
            holdToken = PosStockHoldService.parseToken(dto.getHoldToken());
        }
        Map<Long, Integer> heldByOthers = holdService.sumActiveHoldsExcluding(holdToken);

        List<SaleItemResponse> allocatedItems = new ArrayList<>();
        String branch = StringUtils.isNotBlank(dto.getBranch()) ? dto.getBranch().trim() : null;
        for (SaleCartItemDto item : dto.getItems()) {
            int requiredQty = item.getQty();
            List<Batch> matching = batchQueryService.findAvailableBySkuFefo(item.getSku(), branch);
            int totalAvailable = matching.stream()
                .mapToInt(b -> Math.max(0, b.getStock() - heldByOthers.getOrDefault(b.getId(), 0)))
                .sum();
            if (totalAvailable < requiredQty) {
                throw new UserInformException(
                    "Insufficient stock for " + (StringUtils.isNotBlank(item.getName()) ? item.getName() : item.getSku())
                        + ". Available: " + totalAvailable + ", Requested: " + requiredQty
                );
            }

            List<SaleAllocResponse> allocList = new ArrayList<>();
            int remaining = requiredQty;
            for (Batch b : matching) {
                if (remaining <= 0) {
                    break;
                }
                int available = Math.max(0, b.getStock() - heldByOthers.getOrDefault(b.getId(), 0));
                if (available <= 0) {
                    continue;
                }
                int take = Math.min(available, remaining);
                batchCommand.updateStock(b, b.getStock() - take);
                allocList.add(saleMapper.toAllocResponse(
                    b.getId(),
                    b.getBatchNo(),
                    take,
                    PharmacyFormats.expiry(b.getExpiry()),
                    b.getBranch()
                ));
                remaining -= take;
            }

            BigDecimal price = item.getPrice();
            allocatedItems.add(saleMapper.toItemResponse(
                item.getName(), item.getSku(), requiredQty, price, allocList
            ));
        }

        BigDecimal subtotal = allocatedItems.stream()
            .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQty())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = dto.getDiscount() != null ? dto.getDiscount().max(BigDecimal.ZERO) : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount).max(BigDecimal.ZERO);

        Sale entity = Sale.builder()
            .id(sequences.nextSaleId())
            .saleDate(Instant.now())
            .customer(StringUtils.isNotBlank(dto.getCustomer()) ? dto.getCustomer().trim() : "Walk-in customer")
            .customerId(dto.getCustomerId())
            .payment(StringUtils.isNotBlank(dto.getPayment()) ? dto.getPayment().trim() : "Cash")
            .subtotal(subtotal)
            .discount(discount)
            .total(total)
            .itemsJson(saleMapper.serializeItems(allocatedItems))
            .build();
        entity = saleCommand.saveAndReturn(entity);

        if (holdToken != null) {
            holdService.clear(holdToken.toString());
        }

        opsAuditService.log(
            auditActorResolver.username(),
            auditActorResolver.role(),
            "Sale",
            entity.getId(),
            allocatedItems.size() + " items total ৳ " + String.format("%.2f", total) + " (" + entity.getPayment() + ")"
        );

        return saleMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public BigDecimal revenueTotal() {
        return saleQueryService.revenueTotal();
    }

    @Transactional(readOnly = true)
    public long saleCount() {
        return saleQueryService.saleCount();
    }

    @Transactional(readOnly = true)
    public Page<SaleResponse> searchPage(SaleSearchDto searchDto) {
        Page<Sale> page = saleQueryService.searchPage(searchDto);
        List<SaleResponse> content = page.getContent().stream()
            .map(saleMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> searchList(SaleSearchDto searchDto) {
        return saleQueryService.searchList(searchDto).stream()
            .map(saleMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> searchTerm(SaleSearchDto searchDto) {
        return saleQueryService.searchTerm(searchDto).stream()
            .map(saleMapper::toResponse)
            .collect(Collectors.toList());
    }

}
