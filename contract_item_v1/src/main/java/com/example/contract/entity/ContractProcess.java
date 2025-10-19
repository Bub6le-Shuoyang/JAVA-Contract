package com.example.contract.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "contract_process")
public class ContractProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonSerialize(using = ToStringSerializer.class) // 确保ID序列化为字符串
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class) // 合同ID也序列化为字符串
    private Long contractId;

    private String type;
    private String operator;

    @Column(columnDefinition = "TEXT")
    private String comment;

    private String status;

    @Temporal(TemporalType.TIMESTAMP)
    private Date operateTime;

    @Column(name = "name")
    private String name;
}