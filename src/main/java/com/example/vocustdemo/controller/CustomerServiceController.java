package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.CustomerService;
import com.example.vocustdemo.service.ICustomerServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customer-service")
public class CustomerServiceController {
    @Autowired
    private ICustomerServiceService customerService;

    @GetMapping("/list")
    public Result<List<CustomerService>> list() {
        return Result.success(customerService.list());
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody CustomerService cs) {
        return Result.success(customerService.saveOrUpdate(cs));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(customerService.removeById(id));
    }

    @GetMapping("/{id}")
    public Result<CustomerService> detail(@PathVariable Long id) {
        return Result.success(customerService.getById(id));
    }
}

