package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.QualityCheckReport;
import com.example.vocustdemo.service.IQualityCheckReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/report")
public class QualityCheckReportController {
    @Autowired
    private IQualityCheckReportService reportService;

    @GetMapping("/list")
    public Result<List<QualityCheckReport>> list() {
        return Result.success(reportService.list());
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody QualityCheckReport report) {
        return Result.success(reportService.saveOrUpdate(report));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(reportService.removeById(id));
    }

    @GetMapping("/{id}")
    public Result<QualityCheckReport> detail(@PathVariable Long id) {
        return Result.success(reportService.getById(id));
    }
}

