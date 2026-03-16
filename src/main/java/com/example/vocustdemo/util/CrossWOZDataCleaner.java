package com.example.vocustdemo.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class CrossWOZDataCleaner {

    public static void main(String[] args) {
        // 1. 读取 CrossWOZ train.json 文件
        // 请替换为你的实际路径，例如项目根目录下的 data/crosswoz/train.json
        String jsonPath = "F:/CrossWOZ-master/data/crosswoz/train.json";

        if (!FileUtil.exist(jsonPath)) {
            System.err.println("错误：找不到该文件，请修改 jsonPath 变量: " + jsonPath);
            return;
        }

        String jsonContent = FileUtil.readUtf8String(jsonPath);
        JSONObject allData = JSONUtil.parseObj(jsonContent);

        List<String> sqlList = new ArrayList<>();
        int sessionCount = 0;

        // 2. 遍历所有对话，提取酒店领域的
        for (String sessionId : allData.keySet()) {
            JSONObject session = allData.getJSONObject(sessionId);
            JSONArray messages = session.getJSONArray("messages");

            // 简单判断是否为酒店领域（可根据实际需求调整）
            boolean isHotelDomain = false;
            StringBuilder sessionContent = new StringBuilder();
            for (int i = 0; i < messages.size(); i++) {
                JSONObject msg = messages.getJSONObject(i);
                String role = msg.getStr("role");
                String content = msg.getStr("content");
                sessionContent.append("[").append(role).append("] ").append(content).append("\n");
                if (content.contains("酒店") || content.contains("房间") || content.contains("预订")) {
                    isHotelDomain = true;
                }
            }

            if (isHotelDomain && sessionCount < 100) { // 只取前100条，足够测试
                // 3. 生成 INSERT SQL
                String sql = String.format(
                        "INSERT INTO service_session (session_id, store_id, service_id, customer_name, session_content, channel, start_time) " +
                                "VALUES ('%s', 1, 1, '客户%d', '%s', 'ota', NOW());",
                        sessionId, sessionCount + 1, sessionContent.toString().replace("'", "''")
                );
                sqlList.add(sql);
                sessionCount++;
            }
        }

        // 4. 写入 SQL 文件
        String outputPath = "F:/hotel_session_data.sql"; // 替换为你的输出路径
        FileUtil.writeUtf8Lines(sqlList, new File(outputPath));
        System.out.println("数据清洗完成！共生成 " + sessionCount + " 条会话数据，SQL文件已保存到：" + outputPath);
    }
}

