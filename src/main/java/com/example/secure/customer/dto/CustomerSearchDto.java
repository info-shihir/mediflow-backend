package com.example.secure.customer.dto;

import com.example.secure.common.dto.SearchDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSearchDto extends SearchDto {

    private Long id;
    private List<Long> idList;
    private String customerCode;
    private String fullName;
    private String phone;
    private String status;
    private String searchTerm;
    private Boolean enabled;
}
