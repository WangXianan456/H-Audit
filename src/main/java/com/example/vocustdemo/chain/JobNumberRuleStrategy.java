package com.example.vocustdemo.chain;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class JobNumberRuleStrategy implements QualityCheckRuleStrategy {

    @Override
    public String getRuleType() {
        return "job_number";
    }

    @Override
    public Map<String, Object> check(ServiceSession session, QualityCheckRule rule) {
        Map<String, Object> result = new HashMap<>();
        result.put("passed", true);
        result.put("deductScore", 0);
        result.put("violationContent", "");

        String content = session.getSessionContent();
        JSONObject ruleContent = JSON.parseObject(rule.getRuleContent());

        Boolean required = ruleContent.getBoolean("required");
        if (required != null && required) {
             // Simple regex to check for job number patterns (e.g., "工号", "number")
             // Adjust regex as needed based on actual data patterns
             // For CrossWOZ or demo data, we might look for explicit "工号" mention
             // or just pretend it's passed if not strict.
             // Let's assume we look for "工号" key word.
             boolean hasJobNumber = content.contains("工号") || content.matches(".*\\d{3,}.*"); // Contains "工号" or 3+ digits

             if (!hasJobNumber) {
                 result.put("passed", false);
                 result.put("deductScore", rule.getScore());
                 result.put("violationContent", "未检测到工号播报");
             }
        }

        return result;
    }
}

