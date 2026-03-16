package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("quality_check_rule")
public class QualityCheckRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    private String ruleCode;
    private String ruleType;
    private String ruleContent;
    private Integer score;
    private Integer enabled;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

