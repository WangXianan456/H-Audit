package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.ServiceSession;
import com.example.vocustdemo.service.IQualityCheckService;
import com.example.vocustdemo.service.IQualityCheckReportService;
import com.example.vocustdemo.service.IServiceSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "会话管理", description = "客服会话管理与质检")
@RestController
@RequestMapping("/session")
public class ServiceSessionController {

    @Autowired
    private IServiceSessionService sessionService;

    @Autowired
    private IQualityCheckReportService reportService;

    @Autowired
    private IQualityCheckService qualityCheckService;

    @Operation(summary = "上传会话")
    @PostMapping("/upload")
    public Result<Boolean> uploadSession(@RequestBody ServiceSession session) {
        boolean saved = sessionService.save(session);
        if (saved) {
            // Trigger check asynchronously or synchronously
            // For MVP, synchronous is fine
            qualityCheckService.executeQualityCheck(session);
        }
        return Result.success(saved);
    }

    @Operation(summary = "获取会话列表")
    @GetMapping("/list")
    public Result<List<ServiceSession>> listSessions() {
        return Result.success(sessionService.list());
    }

    @Operation(summary = "手动执行质检")
    @PostMapping("/check/{id}")
    public Result<Void> checkSession(@PathVariable Long id) {
        qualityCheckService.executeQualityCheck(id);
        return Result.success();
    }

    @Operation(summary = "全量质检分析(数据库批处理)")
    @PostMapping("/analyze-all")
    public Result<Map<String, Object>> analyzeAllSessions() {
        // 1. Clear old reports to avoid duplicates for demo purposes
        reportService.remove(null);

        List<ServiceSession> allSessions = sessionService.list();
        int successCount = 0;
        int total = allSessions.size();

        for (ServiceSession session : allSessions) {
            try {
                // 执行质检
                qualityCheckService.executeQualityCheck(session);
                successCount++;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalSessions", total);
        result.put("successfullyAnalyzed", successCount);
        result.put("message", "已完成全量数据质检分析，请前往【统计分析】查看最新报表。");

        return Result.success(result);
    }
}
