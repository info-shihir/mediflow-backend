package com.example.secure.customer.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.customer.dto.CustomerDto;
import com.example.secure.customer.entity.Customer;
import com.example.secure.customer.repository.CustomerRepository;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerValidatorService {

    private static final Set<String> STATUSES = Set.of("Active", "Inactive");

    private final CustomerRepository customerRepository;

    public Customer ifFoundByIdReturnElseThrow(Long id) {
        Objects.requireNonNull(id);
        return customerRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Customer not found with id: [%s]", id)));
    }

    public void validateCreate(CustomerDto dto) {
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        if (StringUtils.isNotBlank(dto.getPhone())
            && customerRepository.existsByPhoneIgnoreCase(dto.getPhone().trim())) {
            throw new UserInformException("A customer with this phone already exists");
        }
    }

    public void validateUpdate(CustomerDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Customer id is required");
        }
        requireCoreFields(dto);
        validateStatus(dto.getStatus());
        Customer existing = ifFoundByIdReturnElseThrow(dto.getId());
        if (StringUtils.isNotBlank(dto.getPhone())) {
            String phone = dto.getPhone().trim().toLowerCase(Locale.ROOT);
            String current = existing.getPhone() == null ? "" : existing.getPhone().toLowerCase(Locale.ROOT);
            if (!phone.equals(current) && customerRepository.existsByPhoneIgnoreCase(dto.getPhone().trim())) {
                throw new UserInformException("A customer with this phone already exists");
            }
        }
    }

    public Long requireId(CustomerDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new UserInformException("Customer id is required");
        }
        return dto.getId();
    }

    private void requireCoreFields(CustomerDto dto) {
        if (dto == null) {
            throw new UserInformException("Customer details are required");
        }
        if (StringUtils.isBlank(dto.getFullName())) {
            throw new UserInformException("Full name is required");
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
