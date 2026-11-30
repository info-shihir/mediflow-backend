package com.example.secure.order.service;

import com.example.secure.access.Grants;
import com.example.secure.order.dto.OrderDto;
import com.example.secure.order.dto.OrderSearchDto;
import com.example.secure.order.dto.response.OrderResponse;
import com.example.secure.order.entity.Order;
import com.example.secure.order.service.command.OrderCommand;
import com.example.secure.order.service.mapper.OrderMapper;
import com.example.secure.order.service.query.OrderQueryService;
import com.example.secure.order.service.validator.OrderValidatorService;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderValidatorService orderValidatorService;
    private final OrderMapper orderMapper;
    private final OrderCommand orderCommand;
    private final OrderQueryService orderQueryService;

    @Transactional(readOnly = true)
    public Page<OrderResponse> searchPage(OrderSearchDto searchDto, Authentication auth) {
        String ownerFilter = Grants.has(auth, "order:read-all") ? null : auth.getName();
        Page<Order> page = orderQueryService.searchPage(searchDto, ownerFilter);
        return new PageImpl<>(
            page.getContent().stream().map(orderMapper::toResponse).collect(Collectors.toList()),
            page.getPageable(),
            page.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return orderMapper.toResponse(orderValidatorService.ifFoundByIdReturnElseThrow(id));
    }

    @Transactional
    public OrderResponse save(OrderDto dto, Authentication auth) {
        Order entity = new Order(dto.getTitle(), auth.getName());
        entity = orderCommand.saveAndReturn(entity);
        return orderMapper.toResponse(entity);
    }

    @Transactional
    public OrderResponse update(Long id, OrderDto dto) {
        Order order = orderValidatorService.ifFoundByIdReturnElseThrow(id);
        order.rename(dto.getTitle());
        order = orderCommand.updateAndReturn(order);
        return orderMapper.toResponse(order);
    }

    @Transactional
    public void delete(Long id) {
        Order order = orderValidatorService.ifFoundByIdReturnElseThrow(id);
        orderCommand.delete(order);
    }
}