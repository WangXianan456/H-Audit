package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("customer_service")
public class CustomerService {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String serviceName;
    private String serviceNo;
    private Long storeId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

