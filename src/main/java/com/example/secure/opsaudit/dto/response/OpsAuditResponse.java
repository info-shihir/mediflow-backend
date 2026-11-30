package com.example.secure.opsaudit.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OpsAuditResponse {

    private String time;
    private String user;
    private String role;
    private String event;
    private String entity;
    private String details;
}