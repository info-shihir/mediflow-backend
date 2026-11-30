package com.example.secure.transfer.service;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.service.BatchService;
import com.example.secure.inventory.service.command.BatchCommand;
import com.example.secure.inventory.service.query.BatchQueryService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.transfer.dto.StockTransferDto;
import com.example.secure.transfer.dto.StockTransferSearchDto;
import com.example.secure.transfer.dto.TransferReceiveDto;
import com.example.secure.transfer.dto.response.StockTransferResponse;
import com.example.secure.transfer.entity.StockTransfer;
import com.example.secure.transfer.service.command.StockTransferCommand;
import com.example.secure.transfer.service.mapper.StockTransferMapper;
import com.example.secure.transfer.service.query.StockTransferQueryService;
import com.example.secure.transfer.service.validator.StockTransferValidatorService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StockTransferService {

    private final StockTransferValidatorService stockTransferValidatorService;
    private final StockTransferMapper stockTransferMapper;
    private final StockTransferCommand stockTransferCommand;
    private final StockTransferQueryService stockTransferQueryService;
    private final BatchQueryService batchQueryService;
    private final BatchService batchService;
    private final BatchCommand batchCommand;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;

    @Transactional
    public StockTransferResponse save(StockTransferDto dto) {
        stockTransferValidatorService.validateCreate(dto);

        Batch sourceBatch = batchQueryService
            .findBySkuAndBatchNoAndBranch(dto.getSku(), dto.getBatch(), dto.getFrom())
            .orElseThrow(() -> new UserInformException(
                "Batch " + dto.getBatch() + " not found at source branch " + dto.getFrom()
            ));

        int transferQty = Math.max(1, dto.getQty() != null ? dto.getQty() : 1);
        if (sourceBatch.getStock() < transferQty) {
            throw new UserInformException(
                "Insufficient stock at source branch. Available: " + sourceBatch.getStock()
            );
        }

        batchCommand.updateStock(sourceBatch, sourceBatch.getStock() - transferQty);

        StockTransfer entity = StockTransfer.builder()
            .id(sequences.nextTransferId())
            .medicine(sourceBatch.getMedicine() + " · " + sourceBatch.getBatchNo())
            .fromBranch(dto.getFrom())
            .toBranch(dto.getTo())
            .qty(transferQty)
            .status("In transit")
            .batchId(sourceBatch.getId())
            .notes(dto.getNotes())
            .build();
        entity = stockTransferCommand.saveAndReturn(entity);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Branch",
            entity.getId(),
            "Staged transfer: " + transferQty + " units of " + entity.getMedicine()
                + " (" + dto.getFrom() + " → " + dto.getTo() + ")"
        );

        return stockTransferMapper.toResponse(entity);
    }

    @Transactional
    public StockTransferResponse receive(TransferReceiveDto dto) {
        String id = stockTransferValidatorService.requireReceiveId(dto);
        StockTransfer tr = stockTransferValidatorService.ifFoundByIdReturnElseThrow(id);
        stockTransferValidatorService.validateReceive(tr);

        Batch sourceBatch = batchService.require(tr.getBatchId());
        Optional<Batch> destOpt = batchQueryService.findBySkuAndBatchNoAndBranch(
            sourceBatch.getSku(), sourceBatch.getBatchNo(), tr.getToBranch()
        );
        if (destOpt.isPresent()) {
            Batch dest = destOpt.get();
            batchCommand.updateStock(dest, dest.getStock() + tr.getQty());
        } else {
            long newId = sequences.nextBatchId();
            Batch clone = sourceBatch.cloneAtBranch(newId, tr.getToBranch(), tr.getQty());
            batchCommand.saveAndReturn(clone);
        }

        tr.setStatus("Received");
        tr = stockTransferCommand.updateAndReturn(tr);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Branch",
            tr.getId(),
            "Received transfer " + tr.getQty() + " units at " + tr.getToBranch()
        );

        return stockTransferMapper.toResponse(tr);
    }

    @Transactional(readOnly = true)
    public Page<StockTransferResponse> searchPage(StockTransferSearchDto searchDto) {
        Page<StockTransfer> page = stockTransferQueryService.searchPage(searchDto);
        List<StockTransferResponse> content = page.getContent().stream()
            .map(stockTransferMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<StockTransferResponse> searchList(StockTransferSearchDto searchDto) {
        return stockTransferQueryService.searchList(searchDto).stream()
            .map(stockTransferMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockTransferResponse> searchTerm(StockTransferSearchDto searchDto) {
        return stockTransferQueryService.searchTerm(searchDto).stream()
            .map(stockTransferMapper::toResponse)
            .collect(Collectors.toList());
    }

    private static String auditUsername(String user) {
        return StringUtils.isNotBlank(user) ? user.trim() : "Alex Smith";
    }

    private static String auditRole(String role) {
        return StringUtils.isNotBlank(role) ? role.trim() : "Administrator";
    }
}