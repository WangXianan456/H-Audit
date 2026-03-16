package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("service_session")
public class ServiceSession {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sessionId;
    private Long storeId;
    private Long serviceId;
    private String customerName;
    private String customerPhone;
    private String sessionContent;
    private String channel;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

