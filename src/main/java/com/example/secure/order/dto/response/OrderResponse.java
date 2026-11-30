package com.example.secure.order.dto.response;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderResponse {

    private Long id;
    private String title;
    private String owner;
    private Instant createdAt;
}