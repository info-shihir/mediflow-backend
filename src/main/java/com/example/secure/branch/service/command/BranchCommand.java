package com.example.secure.branch.service.command;

import com.example.secure.branch.entity.Branch;
import com.example.secure.branch.repository.BranchRepository;
import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BranchCommand {

    private final CurrentUserProvider currentUserProvider;
    private final BranchRepository branchRepository;

    public Branch saveAndReturn(Branch branch) {
        setAuditable(branch);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(branch.getCreatedBy())) {
            branch.setCreatedBy(user.getUsername());
        }
        branch.setLastModifiedBy(user.getUsername());
        return branchRepository.save(branch);
    }

    public Branch updateAndReturn(Branch branch) {
        setAuditable(branch);
        branch.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        return branchRepository.save(branch);
    }

    private void setAuditable(Branch branch) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        branch.setUserBranchId(user.getBranchId());
        branch.setUserCompanyId(user.getCompanyId());
        branch.setUserBuildingId(user.getBuildingId());
    }
}
