package com.example.contract.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import javax.persistence.*; // 确保引入JPA相关的包
import java.util.Date;

@Data
@Entity // 【关键】为JPA恢复@Entity注解
@Table(name = "contract") // 为JPA恢复@Table注解
public class Contract {

    @Id // 【关键】为JPA恢复@Id注解
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 【关键】为JPA恢复ID生成策略
    @TableId(type = IdType.AUTO) // 保留MyBatis-Plus的注解，与JPA的IDENTITY策略一致
    @JsonSerialize(using = ToStringSerializer.class) // 【关键】保留此注解，解决前端精度丢失问题
    private Long id;

    private String name;
    private String client;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_time")
    private Date createdTime;

    private String status;

    @Column(name = "attachment_path")
    private String attachmentPath;

    @Column(name = "created_by")
    private String createdBy;
}