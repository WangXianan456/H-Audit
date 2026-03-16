package com.example.vocustdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.vocustdemo.entity.QualityCheckReport;
import com.example.vocustdemo.entity.SeriousViolationWarning; // Correcting a likely future need or specific mapper usage if any
import com.example.vocustdemo.mapper.QualityCheckReportMapper; // Need to create this mapper
import com.example.vocustdemo.service.IQualityCheckReportService;
import org.springframework.stereotype.Service;

@Service
public class QualityCheckReportServiceImpl extends ServiceImpl<QualityCheckReportMapper, QualityCheckReport> implements IQualityCheckReportService {
}

