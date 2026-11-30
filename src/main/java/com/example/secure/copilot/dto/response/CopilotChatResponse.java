package com.example.secure.copilot.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CopilotChatResponse {

    private String reply;
    private String source;
    private String timestamp;
}