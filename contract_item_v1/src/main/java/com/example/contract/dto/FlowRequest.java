package com.example.contract.dto;

import lombok.Data;

@Data
public class FlowRequest {
    private Long contractId;
    private String operator;
}