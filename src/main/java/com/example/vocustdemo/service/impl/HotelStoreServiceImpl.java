package com.example.vocustdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.vocustdemo.entity.HotelStore;
import com.example.vocustdemo.mapper.HotelStoreMapper;
import com.example.vocustdemo.service.IHotelStoreService;
import org.springframework.stereotype.Service;

@Service
public class HotelStoreServiceImpl extends ServiceImpl<HotelStoreMapper, HotelStore> implements IHotelStoreService {
}

