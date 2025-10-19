package com.example.contract.dto;

import lombok.Data;

@Data
public class ProcessRequest {
    private Long processId;
    private String comment;
    private String action; // PASS / REJECT
}
