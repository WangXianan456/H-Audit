package com.example.vocustdemo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("hotel_store")
public class HotelStore {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String storeName;
    private String storeCode;
    private String groupName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

