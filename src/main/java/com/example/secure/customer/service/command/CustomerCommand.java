package com.example.secure.customer.service.command;

import com.example.secure.common.security.CurrentUser;
import com.example.secure.common.security.CurrentUserProvider;
import com.example.secure.customer.entity.Customer;
import com.example.secure.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerCommand {

    private final CurrentUserProvider currentUserProvider;
    private final CustomerRepository customerRepository;

    public Customer saveAndReturn(Customer customer) {
        setAuditable(customer);
        CurrentUser user = currentUserProvider.getCurrentUser();
        if (StringUtils.isBlank(customer.getCreatedBy())) {
            customer.setCreatedBy(user.getUsername());
        }
        customer.setLastModifiedBy(user.getUsername());
        return customerRepository.save(customer);
    }

    public Customer updateAndReturn(Customer customer) {
        setAuditable(customer);
        customer.setLastModifiedBy(currentUserProvider.getCurrentUser().getUsername());
        return customerRepository.save(customer);
    }

    public void setAuditable(Customer customer) {
        CurrentUser user = currentUserProvider.getCurrentUser();
        customer.setUserBranchId(user.getBranchId());
        customer.setUserCompanyId(user.getCompanyId());
        customer.setUserBuildingId(user.getBuildingId());
    }
}
