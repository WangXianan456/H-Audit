package com.example.vocustdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.mapper.QualityCheckRuleMapper;
import com.example.vocustdemo.service.IQualityCheckRuleService;
import org.springframework.stereotype.Service;

@Service
public class QualityCheckRuleServiceImpl extends ServiceImpl<QualityCheckRuleMapper, QualityCheckRule> implements IQualityCheckRuleService {
}

