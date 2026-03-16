package com.example.vocustdemo.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.csv.CsvReader;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.example.vocustdemo.common.Result;
import com.example.vocustdemo.entity.QualityCheckReport;
import com.example.vocustdemo.entity.ServiceSession;
import com.example.vocustdemo.service.IQualityCheckReportService;
import com.example.vocustdemo.service.IQualityCheckService;
import com.example.vocustdemo.service.IServiceSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "模拟数据生成", description = "用于演示的实时数据模拟")
@RestController
@RequestMapping("/simulation")
public class SimulationController {

    @Autowired
    private IServiceSessionService sessionService;

    @Autowired
    private IQualityCheckService qualityCheckService;

    @Autowired
    private IQualityCheckReportService reportService;

    private List<String> reviewCache = new ArrayList<>();

    // 默认路径，根据实际部署可能需要调整
    private static final String CSV_REL_PATH = "data/ChnSentiCorp_htl_all.csv";
    private static final String CSV_ABS_PATH = "F:\\AAARepository\\VocustDemo\\data\\ChnSentiCorp_htl_all.csv";

    @PostConstruct
    public void init() {
        // Load CSV data into memory
        try {
            String path = CSV_REL_PATH;
            if (!FileUtil.exist(path)) {
                path = CSV_ABS_PATH;
            }

            if (FileUtil.exist(path)) {
                CsvReader reader = CsvUtil.getReader();
                List<CsvRow> rows = reader.read(FileUtil.file(path), StandardCharsets.UTF_8).getRows();

                int start = 0;
                if (!rows.isEmpty()) {
                    CsvRow first = rows.get(0);
                    // Skip header
                    if ("label".equalsIgnoreCase(first.get(0)) || "review".equalsIgnoreCase(first.get(1))) {
                        start = 1;
                    }
                }

                for (int i = start; i < rows.size(); i++) {
                    CsvRow row = rows.get(i);
                    // Ensure at least 2 columns
                    if (row.size() >= 2) {
                        reviewCache.add(row.get(1));
                    }
                }
                System.out.println("SimulationController: Loaded " + reviewCache.size() + " reviews for simulation.");
            } else {
                System.err.println("SimulationController: Data file not found! Using fallback data.");
                // Add some default dummy data
                reviewCache.add("这就酒店服务太差了，前台态度恶劣，房间也不干净。");
                reviewCache.add("非常棒的体验，早餐很好吃，服务也周到。");
                reviewCache.add("隔音效果一般，但是位置很方便。");
                reviewCache.add("服务员很有礼貌，下次还会再来。");
                reviewCache.add("房间有异味，要求换房被拒绝，体验极差！");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "生成单条模拟数据")
    @PostMapping("/generate-one")
    public Result<Map<String, Object>> generateOne() {
        if (reviewCache.isEmpty()) {
            return Result.error(500, "No simulation data available");
        }

        // 1. Pick Random Review
        String review = reviewCache.get(RandomUtil.randomInt(reviewCache.size()));

        // 2. Create Session
        ServiceSession session = new ServiceSession();
        String ssid = IdUtil.simpleUUID();
        session.setSessionId(ssid);
        session.setStoreId((long) RandomUtil.randomInt(1, 6)); // Random store 1-5
        session.setServiceId((long) RandomUtil.randomInt(1, 11)); // Random service 1-10
        session.setCustomerName("模拟客户" + RandomUtil.randomInt(1000, 9999));
        session.setCustomerPhone("138" + RandomUtil.randomNumbers(8));
        session.setSessionContent(review); // Simplified: just the review text as content
        session.setChannel("ota");
        session.setStartTime(LocalDateTime.now());

        boolean saved = sessionService.save(session);
        if (!saved) {
            return Result.error(500, "Failed to save session");
        }

        // 3. Execute Check
        try {
            qualityCheckService.executeQualityCheck(session);
        } catch (Exception e) {
            return Result.error(500, "Quality check failed: " + e.getMessage());
        }

        // 4. Retrieve Report (Assuming 1-to-1 mapping and latest)
        // Since executeQualityCheck is synchronous, report should be ready
        QualityCheckReport report = reportService.lambdaQuery()
                .eq(QualityCheckReport::getSessionId, ssid)
                .one();

        Map<String, Object> data = new HashMap<>();
        data.put("session", session);
        data.put("report", report);

        return Result.success(data);
    }
}

