package com.example.secure.employee.service;

import com.example.secure.common.sequence.PharmacySequenceService;
import com.example.secure.employee.dto.EmployeeDto;
import com.example.secure.employee.dto.EmployeeSearchDto;
import com.example.secure.employee.dto.response.EmployeeResponse;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.service.command.EmployeeCommand;
import com.example.secure.employee.service.mapper.EmployeeMapper;
import com.example.secure.employee.service.query.EmployeeQueryService;
import com.example.secure.employee.service.validator.EmployeeValidatorService;
import com.example.secure.session.SessionRevoker;
import com.example.secure.user.UserAccount;
import com.example.secure.user.UserRepository;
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
public class EmployeeService {

    private final EmployeeValidatorService employeeValidatorService;
    private final EmployeeMapper employeeMapper;
    private final EmployeeCommand employeeCommand;
    private final EmployeeQueryService employeeQueryService;
    private final PharmacySequenceService sequences;
    private final UserRepository userRepository;
    private final SessionRevoker sessionRevoker;

    @Transactional
    public EmployeeResponse save(EmployeeDto dto) {
        employeeValidatorService.validateCreate(dto);
        Employee entity = Employee.builder()
            .employeeCode(sequences.nextEmployeeCode())
            .status(StringUtils.isNotBlank(dto.getStatus()) ? dto.getStatus().trim() : "Active")
            .build();
        employeeMapper.apply(entity, dto);
        entity = employeeCommand.saveAndReturn(entity);
        return employeeMapper.toResponse(entity);
    }

    @Transactional
    public EmployeeResponse update(EmployeeDto dto) {
        employeeValidatorService.validateUpdate(dto);
        Long id = employeeValidatorService.requireId(dto);
        Employee entity = employeeValidatorService.ifFoundByIdReturnElseThrow(id);
        String previousStatus = entity.getStatus();
        employeeMapper.apply(entity, dto);
        entity = employeeCommand.updateAndReturn(entity);
        if ("Inactive".equalsIgnoreCase(entity.getStatus())
            && !StringUtils.equalsIgnoreCase(previousStatus, "Inactive")) {
            disableLinkedLogin(entity);
        }
        return employeeMapper.toResponse(entity);
    }

    @Transactional
    public void delete(Long id) {
        Employee entity = employeeValidatorService.ifFoundByIdReturnElseThrow(id);
        entity.setEnabled(false);
        entity.setStatus("Inactive");
        employeeCommand.updateAndReturn(entity);
        disableLinkedLogin(entity);
    }

    private void disableLinkedLogin(Employee entity) {
        userRepository.findByEmployeeId(entity.getId()).ifPresent(this::disableUser);
        if (StringUtils.isNotBlank(entity.getLinkedUsername())) {
            userRepository.findByUsernameIgnoreCase(entity.getLinkedUsername().trim())
                .ifPresent(this::disableUser);
        }
    }

    private void disableUser(UserAccount user) {
        if (!user.isEnabled()) {
            return;
        }
        user.setEnabled(false);
        userRepository.save(user);
        sessionRevoker.revokeAll(user.getUsername());
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchPage(EmployeeSearchDto searchDto) {
        Page<Employee> page = employeeQueryService.searchPage(searchDto);
        List<EmployeeResponse> content = page.getContent().stream()
            .map(employeeMapper::toResponse)
            .collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchList(EmployeeSearchDto searchDto) {
        return employeeQueryService.searchList(searchDto).stream()
            .map(employeeMapper::toResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchTerm(EmployeeSearchDto searchDto) {
        return employeeQueryService.searchTerm(searchDto).stream()
            .map(employeeMapper::toResponse)
            .collect(Collectors.toList());
    }
}
