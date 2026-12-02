package com.example.secure.customer.service;

import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.customer.dto.CustomerDto;
import com.example.secure.customer.dto.CustomerSearchDto;
import com.example.secure.customer.dto.response.CustomerResponse;
import com.example.secure.customer.entity.Customer;
import com.example.secure.customer.service.command.CustomerCommand;
import com.example.secure.customer.service.mapper.CustomerMapper;
import com.example.secure.customer.service.query.CustomerQueryService;
import com.example.secure.customer.service.validator.CustomerValidatorService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerValidatorService customerValidatorService;
    private final CustomerMapper customerMapper;
    private final CustomerCommand customerCommand;
    private final CustomerQueryService customerQueryService;
    private final PharmacySequenceService sequences;

    @Transactional
    public CustomerResponse save(CustomerDto dto) {
        customerValidatorService.validateCreate(dto);
        Customer entity = Customer.builder()
            .customerCode(sequences.nextCustomerCode())
            .status(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active")
            .build();
        customerMapper.apply(entity, dto);
        entity = customerCommand.saveAndReturn(entity);
        return customerMapper.toResponse(entity);
    }

    @Transactional
    public CustomerResponse update(CustomerDto dto) {
        customerValidatorService.validateUpdate(dto);
        Long id = customerValidatorService.requireId(dto);
        Customer entity = customerValidatorService.ifFoundByIdReturnElseThrow(id);
        customerMapper.apply(entity, dto);
        entity = customerCommand.updateAndReturn(entity);
        return customerMapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        Customer entity = customerValidatorService.ifFoundByIdReturnElseThrow(id);
        entity.setEnabled(false);
        entity.setStatus("Inactive");
        customerCommand.updateAndReturn(entity);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> searchPage(CustomerSearchDto searchDto) {
        Page<Customer> page = customerQueryService.searchPage(searchDto);
        List<CustomerResponse> content = page.getContent().stream()
            .map(customerMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> searchList(CustomerSearchDto searchDto) {
        return customerQueryService.searchList(searchDto).stream()
            .map(customerMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> searchTerm(CustomerSearchDto searchDto) {
        return customerQueryService.searchTerm(searchDto).stream()
            .map(customerMapper::toResponse)
            .collect(Collectors.toList());
    }
}
