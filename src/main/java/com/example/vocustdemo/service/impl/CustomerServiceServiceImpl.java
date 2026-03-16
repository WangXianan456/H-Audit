package com.example.vocustdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.vocustdemo.entity.CustomerService;
import com.example.vocustdemo.mapper.CustomerServiceMapper;
import com.example.vocustdemo.service.ICustomerServiceService;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceServiceImpl extends ServiceImpl<CustomerServiceMapper, CustomerService> implements ICustomerServiceService {
}

