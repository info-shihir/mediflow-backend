package com.example.secure.returns.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.returns.entity.ReturnRecord;
import com.example.secure.returns.repository.ReturnRecordRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReturnRecordCommand {

    private final CurrentUserProvider currentUserProvider;
    private final ReturnRecordRepository returnRecordRepository;

    public ReturnRecord saveAndReturn(ReturnRecord record) {
        setAuditable(record);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(record.getCreatedBy())) {
            record.setCreatedBy(user.getUsername());
        }
        record.setLastModifiedBy(user.getUsername());
        returnRecordRepository.save(record);
        return record;
    }

    public ReturnRecord updateAndReturn(ReturnRecord record) {
        setAuditable(record);
        record.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        returnRecordRepository.save(record);
        return record;
    }

    public void setAuditable(ReturnRecord record) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        record.setUserBranchId(user.getBranchId());
        record.setUserCompanyId(user.getCompanyId());
        record.setUserBuildingId(user.getBuildingId());
    }
}