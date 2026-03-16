package com.example.vocustdemo.chain;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NegativeWordRuleStrategy implements QualityCheckRuleStrategy {

    @Override
    public String getRuleType() {
        return "negative";
    }

    @Override
    public Map<String, Object> check(ServiceSession session, QualityCheckRule rule) {
        Map<String, Object> result = new HashMap<>();
        result.put("passed", true);
        result.put("deductScore", 0);
        result.put("violationContent", "");

        String content = session.getSessionContent();
        JSONObject ruleContent = JSON.parseObject(rule.getRuleContent());

        List<String> keywords = null;
        if(ruleContent != null && ruleContent.containsKey("keywords")) {
             keywords = ruleContent.getList("keywords", String.class);
        }

        if (keywords == null) return result;

        List<String> detectedWords = new ArrayList<>();
        for (String keyword : keywords) {
            if (StrUtil.contains(content, keyword)) {
                detectedWords.add(keyword);
            }
        }

        if (!detectedWords.isEmpty()) {
            result.put("passed", false);
            result.put("deductScore", rule.getScore());
            result.put("violationContent", "检测到负面词汇：" + String.join(", ", detectedWords));
        }

        return result;
    }
}

