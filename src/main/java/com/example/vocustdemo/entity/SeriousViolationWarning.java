package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("serious_violation_warning")
public class SeriousViolationWarning {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String warningNo;
    private Long reportId;
    private String sessionId;
    private Long storeId;
    private Long serviceId;
    private String violationType;
    private String violationContent;
    private String warningLevel;
    private Boolean handled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

