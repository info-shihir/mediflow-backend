package com.example.secure.copilot.controller;

import com.example.secure.common.model.ApiResponse;
import com.example.secure.common.model.ApiResponseEntityFactory;
import com.example.secure.copilot.dto.CopilotChatDto;
import com.example.secure.copilot.dto.response.CopilotChatResponse;
import com.example.secure.copilot.service.CopilotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/copilot/chat", produces = {"application/json"})
@RequiredArgsConstructor
public class CopilotController {

    private final ApiResponseEntityFactory responseFactory;
    private final CopilotService copilotService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Copilot', 'use')")
    public ResponseEntity<ApiResponse<CopilotChatResponse>> chat(@RequestBody CopilotChatDto dto) {
        return responseFactory.getResponse(copilotService.chat(dto));
    }
}