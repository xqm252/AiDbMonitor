package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.DbMonitorRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据库监控记录 Service 测试
 */
@SpringBootTest
class DbMonitorRecordServiceTest {

    @Autowired
    private DbMonitorRecordService dbMonitorRecordService;

    @Test
    @DisplayName("查询最近 N 条记录")
    void listRecent() {
        assertFalse(dbMonitorRecordService.listRecent(5).isEmpty());
    }

    @Test
    @DisplayName("按时间范围查询")
    void listByTimeRange() {
        LocalDateTime start = LocalDateTime.now().minusHours(3);
        LocalDateTime end = LocalDateTime.now();
        var list = dbMonitorRecordService.listByTimeRange(start, end);
        assertNotNull(list);
        // 至少应有我们插入的 6 条演示数据
        assertTrue(list.size() >= 6);
    }

    @Test
    @DisplayName("按告警级别查询 CRITICAL")
    void listByAlertLevelCritical() {
        var list = dbMonitorRecordService.listByAlertLevel("CRITICAL");
        assertNotNull(list);
        assertFalse(list.isEmpty());
        list.forEach(r -> assertEquals("CRITICAL", r.getAlertLevel()));
    }

    @Test
    @DisplayName("按告警级别查询 WARN")
    void listByAlertLevelWarn() {
        var list = dbMonitorRecordService.listByAlertLevel("WARN");
        assertNotNull(list);
        assertFalse(list.isEmpty());
        list.forEach(r -> assertEquals("WARN", r.getAlertLevel()));
    }

    @Test
    @DisplayName("新增一条监控记录")
    void create() {
        DbMonitorRecord record = DbMonitorRecord.builder()
                .dbConnName("测试连接")
                .dbHost("192.168.1.1")
                .dbPort(3306)
                .dbName("test_db")
                .cpuUsagePct(new BigDecimal("50.00"))
                .ioUsagePct(new BigDecimal("30.00"))
                .memoryUsagePct(new BigDecimal("60.00"))
                .connectionsActive(10)
                .executionTimeMs(200L)
                .alertLevel("INFO")
                .checkAt(LocalDateTime.now())
                .build();
        DbMonitorRecord created = dbMonitorRecordService.create(record);
        assertNotNull(created.getId());
        assertEquals("测试连接", created.getDbConnName());
    }
}
