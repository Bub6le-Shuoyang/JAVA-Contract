package com.example.contract.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.util.Date;

@Data
public class SignedContractDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    
    private String name;
    private String client;
    private String content;
    private Date createdTime;
    private String status;
    private String attachmentPath;
    private String createdBy;
    
    // 签订相关信息
    private String signedBy;      // 签订人
    private Date signedTime;      // 签订时间
    private String signingInfo;   // 签订备注信息
}
