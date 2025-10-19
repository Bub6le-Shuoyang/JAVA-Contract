package com.example.contract.dto;

import lombok.Data;

@Data
public class SigningRequest {
    private Long contractId;
    private String operator;
    private String signingInfo;
    private Long userId; // 可以保留但不使用
}