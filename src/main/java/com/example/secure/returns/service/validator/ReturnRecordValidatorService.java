package com.example.secure.returns.service.validator;

import com.example.secure.common.exception.UserInformException;
import com.example.secure.returns.dto.ReturnStatusDto;
import com.example.secure.returns.entity.ReturnRecord;
import com.example.secure.returns.repository.ReturnRecordRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReturnRecordValidatorService {

    private final ReturnRecordRepository returnRecordRepository;

    public ReturnRecord ifFoundByIdReturnElseThrow(String id) {
        Objects.requireNonNull(id);
        return returnRecordRepository.findById(id)
            .orElseThrow(() -> new UserInformException(String.format("Return record not found with id: [%s]", id)));
    }

    public void validateStatusUpdate(ReturnStatusDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getStatus())) {
            throw new UserInformException("Status is required");
        }
        if (!"Refunded".equals(dto.getStatus()) && !"Rejected".equals(dto.getStatus())) {
            throw new UserInformException("Status must be Refunded or Rejected");
        }
    }

    public String requireStatusId(ReturnStatusDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getId())) {
            throw new UserInformException("Return record id is required");
        }
        return dto.getId().trim();
    }
}