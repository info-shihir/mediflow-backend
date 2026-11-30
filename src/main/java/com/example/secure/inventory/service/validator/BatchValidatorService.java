package com.example.secure.inventory.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.inventory.dto.BatchDto;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.repository.BatchRepository;
import com.example.secure.inventory.service.query.BatchQueryService;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BatchValidatorService {

    private static final String DEFAULT_BRANCH = "Dhanmondi";

    private final BatchRepository batchRepository;
    private final BatchQueryService batchQueryService;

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
        if (dto.getStock() != null && dto.getStock() < 0) {
            throw new UserInformException("Stock cannot be negative");
        }
        if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new UserInformException("Price cannot be negative");
        }
        if (dto.getCost() != null && dto.getCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new UserInformException("Cost cannot be negative");
        }
        String branch = StringUtils.isNotBlank(dto.getBranch()) ? dto.getBranch().trim() : DEFAULT_BRANCH;
        batchQueryService.findBySkuAndBatchNoAndBranch(dto.getSku().trim(), dto.getBatch().trim(), branch)
            .ifPresent(existing -> {
                throw new UserInformException(
                    "A batch already exists for SKU " + dto.getSku().trim()
                        + " / lot " + dto.getBatch().trim()
                        + " at " + branch
                );
            });
    }

    public void validateUpdate(BatchDto dto) {
        if (dto.getStock() != null && dto.getStock() < 0) {
            throw new UserInformException("Stock cannot be negative");
        }
        if (dto.getPrice() != null && dto.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new UserInformException("Price cannot be negative");
        }
        if (dto.getCost() != null && dto.getCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new UserInformException("Cost cannot be negative");
        }
    }
}