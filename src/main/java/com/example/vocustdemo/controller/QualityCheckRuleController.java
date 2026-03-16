package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.QualityCheckRule;
import com.example.vocustdemo.service.IQualityCheckRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "规则管理", description = "质检规则配置")
@RestController
@RequestMapping("/rule")
public class QualityCheckRuleController {

    @Autowired
    private IQualityCheckRuleService ruleService;

    @Operation(summary = "获取规则列表")
    @GetMapping("/list")
    public Result<List<QualityCheckRule>> listRules() {
        return Result.success(ruleService.list());
    }

    @Operation(summary = "添加/修改规则")
    @PostMapping("/save")
    public Result<Boolean> saveRule(@RequestBody QualityCheckRule rule) {
        return Result.success(ruleService.saveOrUpdate(rule));
    }

    @Operation(summary = "删除规则")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRule(@PathVariable Long id) {
        return Result.success(ruleService.removeById(id));
    }
}

