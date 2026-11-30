package com.example.secure.returns.service;

import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.opsaudit.service.OpsAuditService;
import com.example.secure.returns.dto.ReturnRecordDto;
import com.example.secure.returns.dto.ReturnRecordSearchDto;
import com.example.secure.returns.dto.ReturnStatusDto;
import com.example.secure.returns.dto.response.ReturnRecordResponse;
import com.example.secure.returns.entity.ReturnRecord;
import com.example.secure.returns.service.command.ReturnRecordCommand;
import com.example.secure.returns.service.mapper.ReturnRecordMapper;
import com.example.secure.returns.service.query.ReturnRecordQueryService;
import com.example.secure.returns.service.validator.ReturnRecordValidatorService;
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
public class ReturnRecordService {

    private final ReturnRecordValidatorService returnRecordValidatorService;
    private final ReturnRecordMapper returnRecordMapper;
    private final ReturnRecordCommand returnRecordCommand;
    private final ReturnRecordQueryService returnRecordQueryService;
    private final PharmacySequenceService sequences;
    private final OpsAuditService opsAuditService;

    @Transactional
    public ReturnRecordResponse save(ReturnRecordDto dto) {
        BigDecimal amount = dto.getAmount() != null ? dto.getAmount().max(BigDecimal.ZERO) : BigDecimal.ZERO;
        ReturnRecord entity = ReturnRecord.builder()
            .id(sequences.nextReturnId())
            .saleRef(StringUtils.isNotBlank(dto.getSale()) ? dto.getSale().trim() : "Direct")
            .customer(StringUtils.isNotBlank(dto.getCustomer()) ? dto.getCustomer().trim() : "Walk-in customer")
            .item(StringUtils.isNotBlank(dto.getItem()) ? dto.getItem().trim() : "Medicine item")
            .amount(amount)
            .reason(StringUtils.isNotBlank(dto.getReason()) ? dto.getReason().trim() : "Defective packaging")
            .status("Pending approval")
            .notes(dto.getNotes())
            .build();
        entity = returnRecordCommand.saveAndReturn(entity);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Returns",
            entity.getId(),
            "Submitted return request for ৳ " + String.format("%.2f", amount) + " (" + entity.getReason() + ")"
        );

        return returnRecordMapper.toResponse(entity);
    }

    @Transactional
    public ReturnRecordResponse updateStatus(ReturnStatusDto dto) {
        returnRecordValidatorService.validateStatusUpdate(dto);
        String id = returnRecordValidatorService.requireStatusId(dto);
        ReturnRecord ret = returnRecordValidatorService.ifFoundByIdReturnElseThrow(id);
        ret.setStatus(dto.getStatus());
        ret = returnRecordCommand.updateAndReturn(ret);

        opsAuditService.log(
            auditUsername(dto.getUser()),
            auditRole(dto.getRole()),
            "Returns",
            ret.getId(),
            "Return record set to " + dto.getStatus() + " for " + ret.getItem()
        );

        return returnRecordMapper.toResponse(ret);
    }

    @Transactional(readOnly = true)
    public Page<ReturnRecordResponse> searchPage(ReturnRecordSearchDto searchDto) {
        Page<ReturnRecord> page = returnRecordQueryService.searchPage(searchDto);
        List<ReturnRecordResponse> content = page.getContent().stream()
            .map(returnRecordMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<ReturnRecordResponse> searchList(ReturnRecordSearchDto searchDto) {
        return returnRecordQueryService.searchList(searchDto).stream()
            .map(returnRecordMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReturnRecordResponse> searchTerm(ReturnRecordSearchDto searchDto) {
        return returnRecordQueryService.searchTerm(searchDto).stream()
            .map(returnRecordMapper::toResponse)
            .collect(Collectors.toList());
    }

    private static String auditUsername(String user) {
        return StringUtils.isNotBlank(user) ? user.trim() : "Alex Smith";
    }

    private static String auditRole(String role) {
        return StringUtils.isNotBlank(role) ? role.trim() : "Administrator";
    }
}