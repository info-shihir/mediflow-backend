package com.example.secure.branch.service.validator;

import com.example.secure.branch.dto.BranchDto;
import com.example.secure.branch.entity.Branch;
import com.example.secure.branch.repository.BranchRepository;
import com.example.secure.common.exception.UserInformException;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BranchValidatorService {

    private static final Set<String> STATUSES = Set.of("Active", "Inactive");

    private final BranchRepository branchRepository;

    public Branch ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return branchRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Branch not found with id: [%s]", id)));
    }

    public void validateCreate(BranchDto dto) {
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        if (branchRepository.existsByNameIgnoreCaseAndEnabledTrue(dto.getName().trim())) {
            throw new UserInformException("A branch with this name already exists");
        }
    }

    public void validateUpdate(BranchDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Branch id is required");
        }
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        Branch existing = ifFoundByIdReturnElseThrow(dto.getId());
        String name = dto.getName().trim().toLowerCase(Locale.ROOT);
        String current = existing.getName() == null ? "" : existing.getName().toLowerCase(Locale.ROOT);
        if (!name.equals(current) && branchRepository.existsByNameIgnoreCaseAndEnabledTrue(dto.getName().trim())) {
            throw new UserInformException("A branch with this name already exists");
        }
    }

    public Long requireId(BranchDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Branch id is required");
        }
        return dto.getId();
    }

    private void requireCoreFields(BranchDto dto) {
        if (dto == null) {
            throw new UserInformException("Branch details are required");
        }
        if (StringUtils.isBlank(dto.getName())) {
            throw new UserInformException("Branch name is required");
        }
        if (StringUtils.isNotBlank(dto.getContactNumber()) && dto.getContactNumber().trim().length() > 40) {
            throw new UserInformException("Contact number must be 40 characters or fewer");
        }
        if (StringUtils.isNotBlank(dto.getAddress()) && dto.getAddress().trim().length() > 500) {
            throw new UserInformException("Address must be 500 characters or fewer");
        }
    }

    private void validateStatus(String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }
        if (!STATUSES.contains(status.trim())) {
            throw new UserInformException("Status must be Active or Inactive");
        }
    }
}
