package com.example.contract.dto;

import lombok.Data;
import java.util.List;

@Data
public class AssignRequest {
    private Long contractId;
    private List<String> assignees;
    private String operator;
}