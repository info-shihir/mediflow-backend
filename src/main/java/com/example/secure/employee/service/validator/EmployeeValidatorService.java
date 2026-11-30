package com.example.secure.employee.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.employee.dto.EmployeeDto;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.repository.EmployeeRepository;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeValidatorService {

    private static final Set<String> STATUSES = Set.of("Active", "Inactive", "On Leave");

    private final EmployeeRepository employeeRepository;

    public Employee ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return employeeRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Employee not found with id: [%s]", id)));
    }

    public void validateCreate(EmployeeDto dto) {
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        if (StringUtils.isNotBlank(dto.getEmail())
            && employeeRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
            throw new UserInformException("An employee with this email already exists");
        }
    }

    public void validateUpdate(EmployeeDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Employee id is required");
        }
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        Employee existing = ifFoundByIdReturnElseThrow(dto.getId());
        if (StringUtils.isNotBlank(dto.getEmail())) {
            String email = dto.getEmail().trim().toLowerCase(Locale.ROOT);
            String current = existing.getEmail() == null ? "" : existing.getEmail().toLowerCase(Locale.ROOT);
            if (!email.equals(current) && employeeRepository.existsByEmailIgnoreCase(email)) {
                throw new UserInformException("An employee with this email already exists");
            }
        }
    }

    public Long requireId(EmployeeDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Employee id is required");
        }
        return dto.getId();
    }

    private void requireCoreFields(EmployeeDto dto) {
        if (dto == null) {
            throw new UserInformException("Employee details are required");
        }
        if (StringUtils.isBlank(dto.getFullName())) {
            throw new UserInformException("Full name is required");
        }
        if (StringUtils.isBlank(dto.getDesignation())) {
            throw new UserInformException("Designation is required");
        }
        if (StringUtils.isBlank(dto.getBranch())) {
            throw new UserInformException("Branch is required");
        }
    }

    private void validateStatus(String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }
        if (!STATUSES.contains(status.trim())) {
            throw new UserInformException("Status must be Active, Inactive, or On Leave");
        }
    }
}
