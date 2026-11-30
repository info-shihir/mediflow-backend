package com.example.secure.inventory.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.inventory.dto.BatchDto;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.repository.BatchRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BatchValidatorService {

    private final BatchRepository batchRepository;

    public Batch ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return batchRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Batch not found with id: [%s]", id)));
    }

    public void validateCreate(BatchDto dto) {
        if (dto == null
            || StringUtils.isBlank(dto.getMedicine())
            || StringUtils.isBlank(dto.getSku())
            || StringUtils.isBlank(dto.getBatch())) {
            throw new UserInformException("Medicine name, SKU, and batch number are required");
        }
    }
}