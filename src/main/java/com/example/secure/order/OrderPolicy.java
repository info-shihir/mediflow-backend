package com.example.secure.order;

import com.example.secure.access.OwnedResourcePolicy;
import com.example.secure.order.entity.Order;
import com.example.secure.order.repository.OrderRepository;
import java.io.Serializable;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class OrderPolicy extends OwnedResourcePolicy {

    private final OrderRepository orders;

    OrderPolicy(OrderRepository orders) {
        this.orders = orders;
    }

    @Override
    public String type() {
        return "Order";
    }

    @Override
    protected Optional<String> ownerOf(Serializable id) {
        return id instanceof Number n ? orders.findById(n.longValue()).map(Order::getOwner) : Optional.empty();
    }
}