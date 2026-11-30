package com.example.secure.transfer.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.transfer.dto.StockTransferDto;
import com.example.secure.transfer.dto.TransferReceiveDto;
import com.example.secure.transfer.entity.StockTransfer;
import com.example.secure.transfer.repository.StockTransferRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockTransferValidatorService {

    private final StockTransferRepository stockTransferRepository;

    public StockTransfer ifFoundByIdReturnElseThrow(String id) {
        Objects.requireNonNull(id);
        return stockTransferRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Transfer not found with id: [%s]", id)));
    }

    public void validateCreate(StockTransferDto dto) {
        if (dto == null
            || StringUtils.isBlank(dto.getSku())
            || StringUtils.isBlank(dto.getBatch())
            || StringUtils.isBlank(dto.getFrom())
            || StringUtils.isBlank(dto.getTo())) {
            throw new UserInformException("SKU, batch, source, and destination are required");
        }
        if (dto.getFrom().equals(dto.getTo())) {
            throw new UserInformException("Source and destination branches must differ");
        }
        if (dto.getQty() == null || dto.getQty() <= 0) {
            throw new UserInformException("Transfer quantity must be greater than zero");
        }
    }

    public void validateReceive(StockTransfer transfer) {
        if (!"In transit".equals(transfer.getStatus())) {
            throw new UserInformException(
                "Only transfers in transit can be received (current status: " + transfer.getStatus() + ")"
            );
        }
    }

    public String requireReceiveId(TransferReceiveDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getId())) {
            throw new UserInformException("Transfer id is required");
        }
        return dto.getId().trim();
    }
}