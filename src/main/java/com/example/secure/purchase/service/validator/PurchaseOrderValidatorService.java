package com.example.secure.purchase.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.purchase.dto.PurchaseOrderDto;
import com.example.secure.purchase.dto.PurchaseReceiveDto;
import com.example.secure.purchase.entity.PurchaseOrder;
import com.example.secure.purchase.repository.PurchaseOrderRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PurchaseOrderValidatorService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchaseOrder ifFoundByIdReturnElseThrow(String id) {
        Objects.requireNonNull(id);
        return purchaseOrderRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Purchase order not found with id: [%s]", id)));
    }

    public void validateCreate(PurchaseOrderDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getSupplier())) {
            throw new UserInformException("Supplier is required");
        }
    }

    public String requireReceiveId(PurchaseReceiveDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getId())) {
            throw new UserInformException("Purchase order id is required");
        }
        return dto.getId().trim();
    }
}