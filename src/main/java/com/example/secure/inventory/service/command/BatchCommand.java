package com.example.secure.inventory.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.inventory.entity.Batch;
import com.example.secure.inventory.repository.BatchRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BatchCommand {

    private final CurrentUserProvider currentUserProvider;
    private final BatchRepository batchRepository;

    public Batch saveAndReturn(Batch batch) {
        setAuditable(batch);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(batch.getCreatedBy())) {
            batch.setCreatedBy(user.getUsername());
        }
        batch.setLastModifiedBy(user.getUsername());
        batchRepository.save(batch);
        return batch;
    }

    public Batch updateAndReturn(Batch batch) {
        setAuditable(batch);
        batch.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        batchRepository.save(batch);
        return batch;
    }

    public Batch updateStock(Batch batch, int stock) {
        batch.setStock(Math.max(0, stock));
        return updateAndReturn(batch);
    }

    public void delete(Batch batch) {
        batchRepository.delete(batch);
        batchRepository.flush();
    }

    public void setAuditable(Batch batch) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        batch.setUserBranchId(user.getBranchId());
        batch.setUserCompanyId(user.getCompanyId());
        batch.setUserBuildingId(user.getBuildingId());
    }
}