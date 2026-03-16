package com.example.vocustdemo.chain;

import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class QualityCheckChain {

    @Autowired
    private List<QualityCheckRuleStrategy> strategies;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String RULE_CACHE_KEY = "quality:check:rules";

    public Map<String, Object> execute(ServiceSession session, List<QualityCheckRule> rules) {
        Map<String, Object> finalResult = new HashMap<>();
        int totalDeductScore = 0;
        List<Map<String, Object>> detailList = new ArrayList<>();
        boolean passed = true;

        for (QualityCheckRule rule : rules) {
            // Need to handle nulls safely, though database default is 1
            if (rule.getEnabled() == null || rule.getEnabled() != 1) continue;

            for (QualityCheckRuleStrategy strategy : strategies) {
                if (strategy.getRuleType().equals(rule.getRuleType())) {
                    Map<String, Object> checkResult = strategy.check(session, rule);
                    // Append rule info to result for reporting
                    checkResult.put("ruleName", rule.getRuleName());
                    checkResult.put("ruleCode", rule.getRuleCode());

                    detailList.add(checkResult);

                    int deductScore = (int) checkResult.get("deductScore");
                    totalDeductScore += deductScore;
                    if (!(boolean) checkResult.get("passed")) {
                        passed = false;
                    }
                    break;
                }
            }
        }

        int score = Math.max(0, 100 - totalDeductScore);
        finalResult.put("totalScore", score);
        finalResult.put("deductScore", totalDeductScore);
        finalResult.put("passed", passed && score >= 60);
        finalResult.put("detailList", detailList);

        return finalResult;
    }

    // 从Redis缓存获取规则，没有则从数据库查询并缓存
    @SuppressWarnings("unchecked")
    public List<QualityCheckRule> getRulesWithCache(List<QualityCheckRule> dbRules) {
        // Here we are getting passed dbRules just to cache them if not present?
        // Usually we would fetch from DB if cache is empty.
        // The plan snippet suggests this method signature.
        // But to make it useful, it should probably be called like:
        // List<QualityCheckRule> rules = chain.getRulesWithCache(() -> ruleService.list());
        // but Java doesn't do that easily without functional interface.
        // Or the caller provides dbRules only if cache miss?
        // Let's look at the plan again. The plan defines:
        // public List<QualityCheckRule> getRulesWithCache(List<QualityCheckRule> dbRules)
        // usage: cachedRules = ...get(KEY); if null checkRules = dbRules; set(KEY, cachedRules);
        // So the caller is responsible for fetching DB rules if they want to REFRESH or INIT cache?
        // Or the method intends to RETURN the cached ones if present, else use the provided ones and cache them.

        List<QualityCheckRule> cachedRules = (List<QualityCheckRule>) redisTemplate.opsForValue().get(RULE_CACHE_KEY);
        if (cachedRules == null || cachedRules.isEmpty()) {
            cachedRules = dbRules;
            if (dbRules != null && !dbRules.isEmpty()) {
                redisTemplate.opsForValue().set(RULE_CACHE_KEY, cachedRules, 1, TimeUnit.HOURS);
            }
        }
        return cachedRules;
    }
}

