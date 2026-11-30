package com.example.secure.purchase.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.purchase.entity.PurchaseOrder;
import com.example.secure.purchase.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PurchaseOrderCommand {

    private final CurrentUserProvider currentUserProvider;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchaseOrder saveAndReturn(PurchaseOrder order) {
        setAuditable(order);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(order.getCreatedBy())) {
            order.setCreatedBy(user.getUsername());
        }
        order.setLastModifiedBy(user.getUsername());
        purchaseOrderRepository.save(order);
        return order;
    }

    public PurchaseOrder updateAndReturn(PurchaseOrder order) {
        setAuditable(order);
        order.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        purchaseOrderRepository.save(order);
        return order;
    }

    public void setAuditable(PurchaseOrder order) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        order.setUserBranchId(user.getBranchId());
        order.setUserCompanyId(user.getCompanyId());
        order.setUserBuildingId(user.getBuildingId());
    }
}