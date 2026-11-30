package com.example.secure.lookup.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.lookup.LookupType;
import com.example.secure.lookup.dto.LookupValueDto;
import com.example.secure.lookup.entity.LookupValue;
import com.example.secure.lookup.repository.LookupValueRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LookupValueValidatorService {

    private final LookupValueRepository lookupValueRepository;

    public LookupValue ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return lookupValueRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Lookup value not found with id: [%s]", id)));
    }

    public LookupType requireType(String lookupType) {
        if (StringUtils.isBlank(lookupType)) {
            throw new UserInformException("Lookup type is required");
        }
        try {
            return LookupType.require(lookupType);
        } catch (IllegalArgumentException ex) {
            throw new UserInformException("Unknown lookup type: " + lookupType);
        }
    }

    public void validateCreate(LookupValueDto dto) {
        if (dto == null) {
            throw new UserInformException("Lookup value details are required");
        }
        LookupType type = requireType(dto.getLookupType());
        requireValue(dto.getValue());
        String value = dto.getValue().trim();
        if (lookupValueRepository.existsByLookupTypeAndValueIgnoreCaseAndEnabledTrue(type, value)) {
            throw new UserInformException("This value already exists for " + type.getLabel());
        }
    }

    public void validateUpdate(LookupValueDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Lookup value id is required");
        }
        LookupValue existing = ifFoundByIdReturnElseThrow(dto.getId());
        if (Boolean.FALSE.equals(existing.getEnabled())) {
            throw new UserInformException("Cannot update a removed lookup value");
        }
        if (StringUtils.isNotBlank(dto.getValue())) {
            String value = dto.getValue().trim();
            String current = existing.getValue() == null ? "" : existing.getValue();
            if (!value.equalsIgnoreCase(current)
                && lookupValueRepository.existsByLookupTypeAndValueIgnoreCaseAndEnabledTrue(
                    existing.getLookupType(), value)) {
                throw new UserInformException(
                    "This value already exists for " + existing.getLookupType().getLabel());
            }
        }
    }

    public Long requireId(LookupValueDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Lookup value id is required");
        }
        return dto.getId();
    }

    public void requireValue(String value) {
        if (StringUtils.isBlank(value)) {
            throw new UserInformException("Lookup value is required");
        }
        if (value.trim().length() > 150) {
            throw new UserInformException("Lookup value must be 150 characters or fewer");
        }
    }
}
