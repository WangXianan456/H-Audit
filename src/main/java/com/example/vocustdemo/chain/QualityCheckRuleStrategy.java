package com.example.vocustdemo.chain;

import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.entity.ServiceSession;

import java.util.Map;

public interface QualityCheckRuleStrategy {
    String getRuleType();
    Map<String, Object> check(ServiceSession session, QualityCheckRule rule);
}

