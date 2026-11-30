package com.example.secure.transfer.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.transfer.entity.StockTransfer;
import com.example.secure.transfer.repository.StockTransferRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockTransferCommand {

    private final CurrentUserProvider currentUserProvider;
    private final StockTransferRepository stockTransferRepository;

    public StockTransfer saveAndReturn(StockTransfer transfer) {
        setAuditable(transfer);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(transfer.getCreatedBy())) {
            transfer.setCreatedBy(user.getUsername());
        }
        transfer.setLastModifiedBy(user.getUsername());
        stockTransferRepository.save(transfer);
        return transfer;
    }

    public StockTransfer updateAndReturn(StockTransfer transfer) {
        setAuditable(transfer);
        transfer.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        stockTransferRepository.save(transfer);
        return transfer;
    }

    public void setAuditable(StockTransfer transfer) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        transfer.setUserBranchId(user.getBranchId());
        transfer.setUserCompanyId(user.getCompanyId());
        transfer.setUserBuildingId(user.getBuildingId());
    }
}