package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.SeriousViolationWarning;
import com.example.vocustdemo.service.ISeriousViolationWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/warning")
public class SeriousViolationWarningController {
    @Autowired
    private ISeriousViolationWarningService warningService;

    @GetMapping("/list")
    public Result<List<SeriousViolationWarning>> list() {
        return Result.success(warningService.list());
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody SeriousViolationWarning warning) {
        return Result.success(warningService.saveOrUpdate(warning));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(warningService.removeById(id));
    }

    @GetMapping("/{id}")
    public Result<SeriousViolationWarning> detail(@PathVariable Long id) {
        return Result.success(warningService.getById(id));
    }
}

