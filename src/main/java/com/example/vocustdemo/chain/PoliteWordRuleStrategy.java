package com.example.vocustdemo.chain;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PoliteWordRuleStrategy implements QualityCheckRuleStrategy {

    @Override
    public String getRuleType() {
        return "polite";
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

        if (keywords == null || keywords.isEmpty()) {
             // Rule misconfigured or empty, pass by default or handle error
             return result;
        }


        boolean hasPoliteWord = false;
        for (String keyword : keywords) {
            if (StrUtil.contains(content, keyword)) {
                hasPoliteWord = true;
                break;
            }
        }

        if (!hasPoliteWord) {
            result.put("passed", false);
            result.put("deductScore", rule.getScore());
            result.put("violationContent", "会话中未使用礼貌用语（" + String.join(",", keywords) + "）");
        }

        return result;
    }
}

