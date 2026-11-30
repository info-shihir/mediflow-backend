package com.example.secure.pos.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.pos.entity.Sale;
import com.example.secure.pos.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SaleCommand {

    private final CurrentUserProvider currentUserProvider;
    private final SaleRepository saleRepository;

    public Sale saveAndReturn(Sale sale) {
        setAuditable(sale);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(sale.getCreatedBy())) {
            sale.setCreatedBy(user.getUsername());
        }
        sale.setLastModifiedBy(user.getUsername());
        saleRepository.save(sale);
        return sale;
    }

    public Sale updateAndReturn(Sale sale) {
        setAuditable(sale);
        sale.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        saleRepository.save(sale);
        return sale;
    }

    public void setAuditable(Sale sale) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        sale.setUserBranchId(user.getBranchId());
        sale.setUserCompanyId(user.getCompanyId());
        sale.setUserBuildingId(user.getBuildingId());
    }
}