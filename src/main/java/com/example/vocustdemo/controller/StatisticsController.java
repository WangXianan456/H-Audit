package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.HotelStore;
import com.example.vocustdemo.entity.QualityCheckReport;
import com.example.vocustdemo.entity.SeriousViolationWarning;
import com.example.vocustdemo.service.IHotelStoreService;
import com.example.vocustdemo.service.IQualityCheckReportService;
import com.example.vocustdemo.service.ISeriousViolationWarningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "统计分析", description = "质检结果统计报表")
@RestController
@RequestMapping("/stats")
public class StatisticsController {

    @Autowired
    private IQualityCheckReportService reportService;

    @Autowired
    private IHotelStoreService storeService;

    @Autowired
    private ISeriousViolationWarningService warningService;

    @Operation(summary = "质检报告列表")
    @GetMapping("/reports")
    public Result<List<QualityCheckReport>> listReports() {
        return Result.success(reportService.list());
    }

    @Operation(summary = "总体通过率")
    @GetMapping("/pass-rate")
    public Result<Map<String, Object>> getPassRate() {
        long total = reportService.count();
        if (total == 0) {
            return Result.success(Map.of("passRate", 0));
        }
        long passed = reportService.lambdaQuery().eq(QualityCheckReport::getPassed, true).count();

        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("passed", passed);
        data.put("passRate", String.format("%.2f%%", (double) passed / total * 100));

        return Result.success(data);
    }

    @Operation(summary = "门店维度统计")
    @GetMapping("/store-stats")
    public Result<List<Map<String, Object>>> getStoreStats() {
        List<QualityCheckReport> reports = reportService.list();
        List<HotelStore> stores = storeService.list();
        Map<Long, String> storeMap = new HashMap<>();
        stores.forEach(s -> storeMap.put(s.getId(), s.getStoreName()));

        Map<Long, List<QualityCheckReport>> reportsByStore = new HashMap<>();
        for (QualityCheckReport report : reports) {
            reportsByStore.computeIfAbsent(report.getStoreId(), k -> new java.util.ArrayList<>()).add(report);
        }

        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Map.Entry<Long, List<QualityCheckReport>> entry : reportsByStore.entrySet()) {
            Long storeId = entry.getKey();
            List<QualityCheckReport> storeReports = entry.getValue();

            long total = storeReports.size();
            long passed = storeReports.stream().filter(QualityCheckReport::getPassed).count();
            double avgScore = storeReports.stream().mapToInt(QualityCheckReport::getTotalScore).average().orElse(0);
            long warningCount = warningService.lambdaQuery().eq(SeriousViolationWarning::getStoreId, storeId).count();

            Map<String, Object> stats = new HashMap<>();
            stats.put("storeId", storeId);
            stats.put("storeName", storeMap.getOrDefault(storeId, "未知门店"));
            stats.put("totalReviews", total);
            stats.put("passRate", String.format("%.2f%%", (double) passed / total * 100));
            stats.put("avgScore", String.format("%.1f", avgScore));
            stats.put("warningCount", warningCount);

            result.add(stats);
        }

        return Result.success(result);
    }
}
