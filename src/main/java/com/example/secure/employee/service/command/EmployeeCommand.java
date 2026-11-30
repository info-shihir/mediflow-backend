package com.example.secure.employee.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeCommand {

    private final CurrentUserProvider currentUserProvider;
    private final EmployeeRepository employeeRepository;

    public Employee saveAndReturn(Employee employee) {
        setAuditable(employee);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(employee.getCreatedBy())) {
            employee.setCreatedBy(user.getUsername());
        }
        employee.setLastModifiedBy(user.getUsername());
        return employeeRepository.save(employee);
    }

    public Employee updateAndReturn(Employee employee) {
        setAuditable(employee);
        employee.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        return employeeRepository.save(employee);
    }

    public void setAuditable(Employee employee) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        employee.setUserBranchId(user.getBranchId());
        employee.setUserCompanyId(user.getCompanyId());
        employee.setUserBuildingId(user.getBuildingId());
    }
}
