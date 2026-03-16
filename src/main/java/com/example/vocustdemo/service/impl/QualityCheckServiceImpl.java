package com.example.vocustdemo.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.example.vocustdemo.chain.QualityCheckChain;
import com.example.vocustdemo.entity.QualityCheckReport;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.SeriousViolationWarning;
import com.example.vocustdemo.entity.ServiceSession;
import com.example.vocustdemo.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class QualityCheckServiceImpl implements IQualityCheckService {

    @Autowired
    private IServiceSessionService sessionService;

    @Autowired
    private IQualityCheckRuleService ruleService;

    @Autowired
    private IQualityCheckReportService reportService;

    @Autowired
    private ISeriousViolationWarningService warningService;

    @Autowired
    private QualityCheckChain qualityCheckChain;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeQualityCheck(Long sessionId) {
        ServiceSession session = sessionService.getById(sessionId);
        if (session == null) {
            throw new RuntimeException("Session not found: " + sessionId);
        }
        executeQualityCheck(session);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeQualityCheck(ServiceSession session) {
        // 1. Get all enabled rules
        // Note: The caching logic is inside chain.getRulesWithCache(dbRules),
        // so we need to fetch from DB first to pass it, or just pass the full list.
        // It's efficient to list from DB if not too large, or rely on chain to check cache first.
        // But chain.getRulesWithCache takes list as input.
        // Let's assume we fetch all and let chain handle caching or just returning.
        // Actually, if we pass dbRules, we already fetched them.
        // A better pattern would be: chain.getRules(), where chain handles cache vs DB.
        // But following the plan's method signature: getRulesWithCache(dbRules)
        // I will just fetch them here.
        List<QualityCheckRule> rules = ruleService.list();
        rules = qualityCheckChain.getRulesWithCache(rules);

        // 2. Execute Chain
        Map<String, Object> result = qualityCheckChain.execute(session, rules);

        // 3. Save Report
        QualityCheckReport report = new QualityCheckReport();
        report.setReportNo(IdUtil.simpleUUID());
        report.setSessionId(session.getSessionId());
        report.setStoreId(session.getStoreId());
        report.setServiceId(session.getServiceId());
        report.setTotalScore((Integer) result.get("totalScore"));
        report.setDeductScore((Integer) result.get("deductScore"));
        report.setPassed((Boolean) result.get("passed"));
        report.setCheckResult(JSON.toJSONString(result.get("detailList")));
        report.setCheckTime(LocalDateTime.now());
        report.setCreateTime(LocalDateTime.now());

        reportService.save(report);

        // 4. Generate Warning if needed
        List<Map<String, Object>> details = (List<Map<String, Object>>) result.get("detailList");
        for (Map<String, Object> detail : details) {
            if (!(boolean) detail.get("passed")) {
                int score = (int) detail.get("deductScore");
                if (score >= 20) { // Assume >= 20 is serious
                    SeriousViolationWarning warning = new SeriousViolationWarning();
                    warning.setWarningNo(IdUtil.simpleUUID());
                    warning.setReportId(report.getId());
                    warning.setSessionId(session.getSessionId());
                    warning.setStoreId(session.getStoreId());
                    warning.setServiceId(session.getServiceId());
                    warning.setViolationType((String) detail.get("ruleName")); // Use rule name as type
                    warning.setViolationContent((String) detail.get("violationContent"));
                    warning.setWarningLevel("high");
                    warning.setHandled(false);
                    warning.setCreateTime(LocalDateTime.now());
                    warning.setUpdateTime(LocalDateTime.now());

                    warningService.save(warning);
                }
            }
        }
    }
}

