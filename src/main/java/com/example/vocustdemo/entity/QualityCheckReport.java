package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("quality_check_report")
public class QualityCheckReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String reportNo;
    private String sessionId;
    private Long storeId;
    private Long serviceId;
    private Integer totalScore;
    private Integer deductScore;
    private Boolean passed;
    private String checkResult;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
}

