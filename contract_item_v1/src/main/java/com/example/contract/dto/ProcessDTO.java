package com.example.contract.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.util.Date;

@Data
public class ProcessDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long contractId;

    private String contractName;
    private String type;
    private String operator;
    private String comment;
    private String status;
    private Date operateTime;
    private String createdBy;
    private Date createdTime;
    private String client;
}