package com.example.vocustdemo.chain;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HotelFacilityRuleStrategy implements QualityCheckRuleStrategy {

    @Override
    public String getRuleType() {
        return "facility";
    }

    @Override
    public Map<String, Object> check(ServiceSession session, QualityCheckRule rule) {
        Map<String, Object> result = new HashMap<>();
        result.put("passed", true);
        result.put("deductScore", 0);
        result.put("violationContent", "");
        result.put("problemType", "设施问题");

        String content = session.getSessionContent();
        JSONObject ruleContent = JSON.parseObject(rule.getRuleContent());

        List<String> keywords = null;
        if(ruleContent != null && ruleContent.containsKey("keywords")) {
            keywords = ruleContent.getList("keywords", String.class);
        }

        if (keywords == null || keywords.isEmpty()) {
            return result;
        }

        boolean hasProblem = false;
        StringBuilder violationContent = new StringBuilder();
        for (String keyword : keywords) {
            if (StrUtil.contains(content, keyword)) {
                hasProblem = true;
                if(violationContent.length() > 0) violationContent.append("，");
                violationContent.append(keyword);
            }
        }

        if (hasProblem) {
            result.put("passed", false);
            result.put("deductScore", rule.getScore());
            result.put("violationContent", "检测到设施故障关键词：" + violationContent.toString());
        }

        return result;
    }
}

