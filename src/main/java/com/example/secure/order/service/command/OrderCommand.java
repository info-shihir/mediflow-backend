package com.example.secure.order.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.order.entity.Order;
import com.example.secure.order.repository.OrderRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderCommand {

    private final CurrentUserProvider currentUserProvider;
    private final OrderRepository orderRepository;

    public Order saveAndReturn(Order order) {
        setAuditable(order);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(order.getCreatedBy())) {
            order.setCreatedBy(user.getUsername());
        }
        order.setLastModifiedBy(user.getUsername());
        orderRepository.save(order);
        return order;
    }

    public Order updateAndReturn(Order order) {
        setAuditable(order);
        order.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        order.setLastModifiedDate(Instant.now());
        orderRepository.save(order);
        return order;
    }

    public void delete(Order order) {
        orderRepository.delete(order);
        orderRepository.flush();
    }

    public void setAuditable(Order order) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        order.setUserBranchId(user.getBranchId());
        order.setUserCompanyId(user.getCompanyId());
        order.setUserBuildingId(user.getBuildingId());
        if (order.getEnabled() == null) {
            order.setEnabled(true);
        }
    }
}