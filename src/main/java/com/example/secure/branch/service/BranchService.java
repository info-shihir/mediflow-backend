package com.example.secure.branch.service;

import com.example.secure.branch.dto.BranchDto;
import com.example.secure.branch.dto.BranchSearchDto;
import com.example.secure.branch.dto.response.BranchResponse;
import com.example.secure.branch.entity.Branch;
import com.example.secure.branch.repository.BranchRepository;
import com.example.secure.branch.service.command.BranchCommand;
import com.example.secure.branch.service.mapper.BranchMapper;
import com.example.secure.branch.service.validator.BranchValidatorService;
import com.example.secure.common.exception.UserInformException;
import com.example.secure.common.sequence.PharmacySequenceService;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchValidatorService validator;
    private final BranchMapper mapper;
    private final BranchCommand command;
    private final BranchRepository repository;
    private final PharmacySequenceService sequences;

    @Transactional
    public BranchResponse save(BranchDto dto) {
        validator.validateCreate(dto);
        Branch entity = Branch.builder()
            .branchCode(sequences.nextBranchCode())
            .status(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active")
            .build();
        entity.setEnabled(true);
        mapper.apply(entity, dto);
        entity = command.saveAndReturn(entity);
        return mapper.toResponse(entity);
    }

    @Transactional
    public BranchResponse update(BranchDto dto) {
        validator.validateUpdate(dto);
        Long id = validator.requireId(dto);
        Branch entity = validator.ifFoundByIdReturnElseThrow(id);
        mapper.apply(entity, dto);
        entity = command.updateAndReturn(entity);
        return mapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new UserInformException("Branch id is required");
        }
        Branch entity = validator.ifFoundByIdReturnElseThrow(id);
        entity.setEnabled(false);
        entity.setStatus("Inactive");
        command.updateAndReturn(entity);
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> searchList(BranchSearchDto searchDto) {
        BranchSearchDto criteria = searchDto == null ? new BranchSearchDto() : searchDto;
        String term = StringUtils.trimToEmpty(criteria.getSearchTerm()).toLowerCase(Locale.ROOT);
        String status = StringUtils.trimToEmpty(criteria.getStatus());

        return repository.findByEnabledTrueOrderByNameAsc().stream()
            .filter(b -> status.isEmpty() || status.equalsIgnoreCase(StringUtils.defaultString(b.getStatus())))
            .filter(b -> term.isEmpty() || matches(b, term))
            .map(mapper::toResponse)
            .collect(Collectors.toList());
    }

    private static boolean matches(Branch b, String term) {
        return contains(b.getName(), term)
            || contains(b.getBranchCode(), term)
            || contains(b.getAddress(), term)
            || contains(b.getContactNumber(), term)
            || contains(b.getManagerName(), term)
            || contains(b.getEmail(), term);
    }

    private static boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }
}
