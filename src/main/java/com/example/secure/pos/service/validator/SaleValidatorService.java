package com.example.secure.pos.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.pos.dto.SaleCartItemDto;
import com.example.secure.pos.dto.SaleDto;
import com.example.secure.pos.entity.Sale;
import com.example.secure.pos.repository.SaleRepository;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SaleValidatorService {

    private final SaleRepository saleRepository;

    public Sale ifFoundByIdReturnElseThrow(String id) {
        Objects.requireNonNull(id);
        return saleRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Sale not found with id: [%s]", id)));
    }

    public void validateCreate(SaleDto dto) {
        if (dto == null || CollectionUtils.isEmpty(dto.getItems())) {
            throw new UserInformException("Cart items cannot be empty");
        }
        for (SaleCartItemDto item : dto.getItems()) {
            if (item == null || item.getSku() == null || item.getSku().isBlank()) {
                throw new UserInformException("Each cart item requires a SKU");
            }
            if (item.getQty() <= 0) {
                throw new UserInformException(
                    "Quantity must be greater than zero for " + item.getSku()
                );
            }
            if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                throw new UserInformException(
                    "Each cart item requires a non-negative price for " + item.getSku()
                );
            }
        }
    }
}
