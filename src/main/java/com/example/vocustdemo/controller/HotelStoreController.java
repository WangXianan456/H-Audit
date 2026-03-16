package com.example.vocustdemo.controller;

import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.HotelStore;
import com.example.vocustdemo.service.IHotelStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/store")
public class HotelStoreController {
    @Autowired
    private IHotelStoreService storeService;

    @GetMapping("/list")
    public Result<List<HotelStore>> list() {
        return Result.success(storeService.list());
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody HotelStore store) {
        return Result.success(storeService.saveOrUpdate(store));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(storeService.removeById(id));
    }

    @GetMapping("/{id}")
    public Result<HotelStore> detail(@PathVariable Long id) {
        return Result.success(storeService.getById(id));
    }
}

