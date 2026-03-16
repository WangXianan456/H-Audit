package com.example.vocustdemo.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MockHotelSessionDataGenerator {
    private static final String[] POLITE_WORDS = {"您好", "请", "谢谢", "再见", "抱歉", "不好意思"};
    private static final String[] NEGATIVE_WORDS = {"太吵", "脏", "差", "垃圾", "不行", "滚", "服务差"};
    private static final String[] SHIRK_WORDS = {"这不是我们的问题", "不归我们管", "你找别人", "没办法", "我们解决不了"};
    private static final String[] NORMAL_SERVICE = {
        "您好，这里是XX酒店客服，工号001，请问有什么可以帮您？",
        "好的，您的需求我已经记录了，会尽快为您安排。",
        "抱歉给您带来了不好的体验，我们马上为您处理。",
        "感谢您的入住，期待下次为您服务。"
    };

    public static void main(String[] args) {
        List<String> sqlList = new ArrayList<>();
        int sessionCount = 1000; // 可调整生成数量

        for (int i = 1; i <= sessionCount; i++) {
            String sessionId = IdUtil.fastSimpleUUID();
            StringBuilder sessionContent = new StringBuilder();
            boolean hasPoliteWord = RandomUtil.randomBoolean();
            boolean hasNegativeWord = RandomUtil.randomBoolean();
            boolean hasShirk = RandomUtil.randomBoolean();
            boolean hasJobNumber = RandomUtil.randomBoolean();

            sessionContent.append("[客户] 你好，我想咨询一下酒店预订的问题。\n");
            if (hasJobNumber) {
                sessionContent.append("[客服] 您好，这里是XX酒店客服，工号").append(RandomUtil.randomInt(100, 999)).append("，请问有什么可以帮您？\n");
            } else {
                sessionContent.append("[客服] 你好，有什么事？\n");
            }
            sessionContent.append("[客户] 我想订一间大床房，明天入住。\n");
            sessionContent.append("[客服] ").append(RandomUtil.randomEle(NORMAL_SERVICE)).append("\n");
            if (hasNegativeWord) {
                sessionContent.append("[客户] 你们酒店上次太吵了，而且房间也脏，服务太差了！\n");
                if (hasShirk) {
                    sessionContent.append("[客服] ").append(RandomUtil.randomEle(SHIRK_WORDS)).append("\n");
                } else {
                    sessionContent.append("[客服] 非常抱歉，我们会加强管理的。\n");
                }
            }
            if (hasPoliteWord && !hasNegativeWord) {
                sessionContent.append("[客户] 好的，谢谢。\n");
                sessionContent.append("[客服] 不客气，再见。\n");
            }
            String sql = String.format(
                "INSERT INTO service_session (session_id, store_id, service_id, customer_name, session_content, channel, start_time) " +
                "VALUES ('%s', %d, %d, '客户%d', '%s', '%s', NOW());",
                sessionId,
                RandomUtil.randomInt(1, 6),
                RandomUtil.randomInt(1, 11),
                i,
                sessionContent.toString().replace("'", "''"),
                RandomUtil.randomEle(new String[]{"phone", "wechat", "ota"})
            );
            sqlList.add(sql);
        }
        String outputPath = "F:/AAARepository/VocustDemo/mock_hotel_session_data.sql";
        FileUtil.writeUtf8Lines(sqlList, new File(outputPath));
        System.out.println("模拟数据生成完成！共生成 " + sessionCount + " 条会话数据，SQL文件已保存到：" + outputPath);
    }
}

