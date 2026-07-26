package com.itxqm.aidbmonitor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 数据库监控巡检记录实体，对应 db_monitor_record 表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DbMonitorRecord {

    private Long id;
    private String dbConnName;
    private String dbHost;
    private Integer dbPort;
    private String dbName;
    private String slowSqlText;
    private String slowSqlMd5;
    private Long executionTimeMs;
    private Long lockTimeMs;
    private Long rowsExamined;
    private Long rowsSent;
    private String explainResult;
    private BigDecimal cpuUsagePct;
    private BigDecimal ioUsagePct;
    private BigDecimal memoryUsagePct;
    private Integer connectionsActive;
    private String alertLevel;
    private String alertMessage;
    private LocalDateTime checkAt;
    private LocalDateTime createAt;
}
