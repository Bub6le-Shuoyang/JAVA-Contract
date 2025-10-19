package com.example.contract.dto;

import lombok.Data;

@Data
public class ProcessActionRequest {
    private Long processId;
    private Long contractId;  // 新增contractId字段
    private String contractName; // 新增字段
    private String comment;
    private String action;
    private String operator;
}