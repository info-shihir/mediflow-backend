package com.example.secure.lookup.service;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.lookup.LookupType;
import com.example.secure.lookup.dto.LookupValueDto;
import com.example.secure.lookup.dto.LookupValueSearchDto;
import com.example.secure.lookup.dto.response.LookupTypeResponse;
import com.example.secure.lookup.dto.response.LookupValueResponse;
import com.example.secure.lookup.entity.LookupValue;
import com.example.secure.lookup.repository.LookupValueRepository;
import com.example.secure.lookup.service.command.LookupValueCommand;
import com.example.secure.lookup.service.mapper.LookupValueMapper;
import com.example.secure.lookup.service.validator.LookupValueValidatorService;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LookupValueService {

    private final LookupValueValidatorService validator;
    private final LookupValueMapper mapper;
    private final LookupValueCommand command;
    private final LookupValueRepository repository;

    @Transactional(readOnly = true)
    public List<LookupTypeResponse> listTypes() {
        return Arrays.stream(LookupType.values())
            .map(mapper::toTypeResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public LookupValueResponse save(LookupValueDto dto) {
        validator.validateCreate(dto);
        LookupType type = validator.requireType(dto.getLookupType());
        String value = dto.getValue().trim();

        LookupValue entity = repository.findByLookupTypeAndValueIgnoreCase(type, value)
            .orElse(null);

        if (entity != null && Boolean.TRUE.equals(entity.getEnabled())) {
            throw new UserInformException("This value already exists for " + type.getLabel());
        }

        if (entity != null) {
            // Reactivate soft-deleted row
            entity.setEnabled(true);
            entity.setValue(value);
            if (dto.getSortOrder() != null) {
                entity.setSortOrder(dto.getSortOrder());
            }
            entity = command.updateAndReturn(entity);
            return mapper.toResponse(entity);
        }

        int nextOrder = repository.findTopByLookupTypeOrderBySortOrderDesc(type)
            .map(v -> (v.getSortOrder() == null ? 0 : v.getSortOrder()) + 1)
            .orElse(1);

        entity = LookupValue.builder().build();
        mapper.applyCreate(entity, dto, type, nextOrder);
        entity = command.saveAndReturn(entity);
        return mapper.toResponse(entity);
    }

    @Transactional
    public LookupValueResponse update(LookupValueDto dto) {
        validator.validateUpdate(dto);
        Long id = validator.requireId(dto);
        LookupValue entity = validator.ifFoundByIdReturnElseThrow(id);
        mapper.applyUpdate(entity, dto);
        entity = command.updateAndReturn(entity);
        return mapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        if (id == null) {
            throw new UserInformException("Lookup value id is required");
        }
        LookupValue entity = validator.ifFoundByIdReturnElseThrow(id);
        entity.setEnabled(false);
        command.updateAndReturn(entity);
    }

    @Transactional(readOnly = true)
    public List<LookupValueResponse> searchList(LookupValueSearchDto searchDto) {
        LookupValueSearchDto criteria = searchDto == null ? new LookupValueSearchDto() : searchDto;
        List<LookupValue> rows;
        if (StringUtils.isNotBlank(criteria.getLookupType())) {
            LookupType type = validator.requireType(criteria.getLookupType());
            rows = repository.findByLookupTypeAndEnabledTrueOrderBySortOrderAscValueAsc(type);
        } else {
            rows = repository.findByEnabledTrueOrderByLookupTypeAscSortOrderAscValueAsc();
        }

        String term = StringUtils.trimToEmpty(criteria.getSearchTerm()).toLowerCase(Locale.ROOT);
        return rows.stream()
            .filter(v -> term.isEmpty()
                || (v.getValue() != null && v.getValue().toLowerCase(Locale.ROOT).contains(term)))
            .map(mapper::toResponse)
            .collect(Collectors.toList());
    }
}
