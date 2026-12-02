package com.example.secure.pos.hold.dto.response;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PosHoldResponse {

    private UUID holdToken;
    private int lineCount;
    private Instant expiresAt;
}
