package com.example.secure.order.service.mapper;

import com.example.secure.order.dto.response.OrderResponse;
import com.example.secure.order.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order entity) {
        OrderResponse response = new OrderResponse();
        response.setId(entity.getId());
        response.setTitle(entity.getTitle());
        response.setOwner(entity.getOwner());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}