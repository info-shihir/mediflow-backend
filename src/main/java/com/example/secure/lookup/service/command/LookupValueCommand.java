package com.example.secure.lookup.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.lookup.entity.LookupValue;
import com.example.secure.lookup.repository.LookupValueRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LookupValueCommand {

    private final CurrentUserProvider currentUserProvider;
    private final LookupValueRepository lookupValueRepository;

    public LookupValue saveAndReturn(LookupValue entity) {
        setAuditable(entity);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(entity.getCreatedBy())) {
            entity.setCreatedBy(user.getUsername());
        }
        entity.setLastModifiedBy(user.getUsername());
        return lookupValueRepository.save(entity);
    }

    public LookupValue updateAndReturn(LookupValue entity) {
        setAuditable(entity);
        entity.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        return lookupValueRepository.save(entity);
    }

    private void setAuditable(LookupValue entity) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        entity.setUserBranchId(user.getBranchId());
        entity.setUserCompanyId(user.getCompanyId());
        entity.setUserBuildingId(user.getBuildingId());
    }
}
