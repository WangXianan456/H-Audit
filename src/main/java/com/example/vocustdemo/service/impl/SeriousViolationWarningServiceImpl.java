package com.example.vocustdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.vocustdemo.entity.SeriousViolationWarning;
import com.example.vocustdemo.mapper.SeriousViolationWarningMapper;
import com.example.vocustdemo.service.ISeriousViolationWarningService;
import org.springframework.stereotype.Service;

@Service
public class SeriousViolationWarningServiceImpl extends ServiceImpl<SeriousViolationWarningMapper, SeriousViolationWarning> implements ISeriousViolationWarningService {
}

