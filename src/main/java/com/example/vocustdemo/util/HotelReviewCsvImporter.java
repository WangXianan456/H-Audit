package com.example.vocustdemo.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.text.csv.CsvReader;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.text.csv.CsvRow;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class HotelReviewCsvImporter {

    public static void main(String[] args) {
        // 1. 替换为你的CSV文件实际路径
        String csvPath = "F:\\AAARepository\\VocustDemo\\data\\ChnSentiCorp_htl_all.csv";
        // 2. 替换为SQL文件输出路径
        String outputSqlPath = "F:\\AAARepository\\VocustDemo\\hotel_review_data.sql";

        if (!FileUtil.exist(csvPath)) {
            System.err.println("数据文件不存在：" + csvPath);
            return;
        }

        List<String> sqlList = new ArrayList<>();
        // 读取CSV文件
        CsvReader reader = CsvUtil.getReader();

        int count = 0;

        try {
             // Basic reading
             List<CsvRow> rows = reader.read(FileUtil.file(csvPath), StandardCharsets.UTF_8).getRows();

             // First row might be header: "label,review"
             // Let's skip first row if it looks like header
             int start = 0;
             if (rows.size() > 0) {
                 CsvRow first = rows.get(0);
                 if ("label".equalsIgnoreCase(first.get(0)) || "review".equalsIgnoreCase(first.get(1))) {
                     start = 1;
                 }
             }

            for (int i = start; i < rows.size() && count < 200; i++) {
                CsvRow row = rows.get(i);
                 if (row.size() < 2) continue; // Skip bad lines

                String label = row.get(0);
                String reviewContent = row.get(1).replace("'", "''"); // Escape SQL quotes
                String sessionId = IdUtil.fastSimpleUUID();

                // Generate INSERT SQL
                // label 1=positive, 0=negative.
                // store_id 1-5, service_id 1-10
                String sql = String.format(
                        "INSERT INTO service_session (session_id, store_id, service_id, customer_name, session_content, channel, start_time) " +
                                "VALUES ('%s', %d, %d, 'OTA客户%d', '%s', 'ota', NOW());",
                        sessionId,
                        RandomUtil.randomInt(1, 6),
                        RandomUtil.randomInt(1, 11),
                        count + 1,
                        reviewContent
                );
                sqlList.add(sql);
                count++;
            }

            // Write SQL file
            FileUtil.writeUtf8Lines(sqlList, new File(outputSqlPath));
            System.out.println("数据导入SQL生成完成！共生成 " + count + " 条酒店点评数据，文件路径：" + outputSqlPath);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

