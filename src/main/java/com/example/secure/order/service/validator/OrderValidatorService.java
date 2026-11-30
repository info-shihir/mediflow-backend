package com.example.secure.order.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.order.entity.Order;
import com.example.secure.order.repository.OrderRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderValidatorService {

    private final OrderRepository orderRepository;

    public Order ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return orderRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Order not found with id: [%s]", id)));
    }
}