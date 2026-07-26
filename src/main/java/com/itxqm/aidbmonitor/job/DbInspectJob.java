package com.itxqm.aidbmonitor.job;

import com.itxqm.aidbmonitor.client.PythonAgentClient;
import com.itxqm.aidbmonitor.entity.AiTaskRecord;
import com.itxqm.aidbmonitor.entity.DbMonitorRecord;
import com.itxqm.aidbmonitor.mapper.AiTaskRecordMapper;
import com.itxqm.aidbmonitor.mapper.DbMonitorRecordMapper;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 数据库自动巡检 Job
 * <p>
 * 模拟采集目标数据库的 CPU、IO、内存、连接数、慢 SQL 等指标，
 * 超过阈值自动标记告警，并创建 AI 分析任务。
 */
@Slf4j
@Component
public class DbInspectJob implements Job {

    /** Quartz 通过 JobDataMap 传入，Spring 无法直接注入，使用 setter + @Autowired */
    @Setter(onMethod_ = @Autowired)
    private DbMonitorRecordMapper dbMonitorRecordMapper;

    @Setter(onMethod_ = @Autowired)
    private AiTaskRecordMapper aiTaskRecordMapper;

    @Setter(onMethod_ = @Autowired)
    private PythonAgentClient pythonAgentClient;

    private static final Random RANDOM = new Random();

    /* ---- 告警阈值 ---- */
    private static final BigDecimal CPU_WARN = new BigDecimal("70");
    private static final BigDecimal CPU_CRITICAL = new BigDecimal("90");
    private static final BigDecimal IO_WARN = new BigDecimal("60");
    private static final long SLOW_SQL_WARN_MS = 1000L;   // 超过 1 秒算慢查询
    private static final long SLOW_SQL_CRITICAL_MS = 5000L;

    @Override
    public void execute(JobExecutionContext context) {
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        String dbConnName = dataMap.getString("dbConnName");
        String dbHost = dataMap.getString("dbHost");
        String dbName = dataMap.getString("dbName");

        log.info("开始巡检: {}/{} ({})", dbHost, dbName, dbConnName);

        // 1. 模拟采集性能指标
        BigDecimal cpu = randomPct(20, 95);
        BigDecimal io = randomPct(10, 80);
        BigDecimal mem = randomPct(30, 90);
        int connections = RANDOM.nextInt(200);
        long execMs = RANDOM.nextLong(2000) + 50;  // 50ms ~ 2050ms

        // 2. 判断告警级别
        String alertLevel = "INFO";
        StringBuilder alertMsg = new StringBuilder();

        if (cpu.compareTo(CPU_CRITICAL) >= 0) {
            alertLevel = "CRITICAL";
            alertMsg.append("CPU 使用率过高: ").append(cpu).append("%; ");
        } else if (cpu.compareTo(CPU_WARN) >= 0) {
            alertLevel = "WARN";
            alertMsg.append("CPU 使用率偏高: ").append(cpu).append("%; ");
        }
        if (io.compareTo(IO_WARN) >= 0) {
            if (!"CRITICAL".equals(alertLevel)) alertLevel = "WARN";
            alertMsg.append("IO 使用率偏高: ").append(io).append("%; ");
        }

        // 3. 构造慢 SQL 样本（用于后续 AI 优化演示）
        String slowSql = null;
        String slowSqlMd5 = null;
        Long rowsExamined = null;
        Long rowsSent = null;
        if (execMs > SLOW_SQL_WARN_MS) {
            slowSql = generateSampleSlowSql(dbName);
            slowSqlMd5 = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            rowsExamined = RANDOM.nextLong(100000) + 1000;
            rowsSent = RANDOM.nextLong(100);
            alertMsg.append("慢SQL(").append(execMs).append("ms): ").append(slowSql).append("; ");
            if (execMs > SLOW_SQL_CRITICAL_MS) {
                alertLevel = "CRITICAL";
            }
        }

        // 4. 保存巡检记录
        DbMonitorRecord record = DbMonitorRecord.builder()
                .dbConnName(dbConnName)
                .dbHost(dbHost)
                .dbPort(3306)
                .dbName(dbName)
                .cpuUsagePct(cpu)
                .ioUsagePct(io)
                .memoryUsagePct(mem)
                .connectionsActive(connections)
                .slowSqlText(slowSql)
                .slowSqlMd5(slowSqlMd5)
                .executionTimeMs(execMs)
                .lockTimeMs(RANDOM.nextLong(100))
                .rowsExamined(rowsExamined)
                .rowsSent(rowsSent)
                .alertLevel(alertLevel)
                .alertMessage(alertMsg.length() > 0 ? alertMsg.toString() : null)
                .checkAt(LocalDateTime.now())
                .build();
        dbMonitorRecordMapper.insert(record);

        // 5. 异常时自动创建 AI 分析任务并调用 Python Agent
        if (!"INFO".equals(alertLevel)) {
            AiTaskRecord aiTask = AiTaskRecord.builder()
                    .taskType("SQL_OPTIMIZE")
                    .promptContent(buildAiPrompt(record))
                    .modelName("claude-fable-5")
                    .sourceType("AUTO")
                    .sourceRefId(record.getId())
                    .build();
            aiTaskRecordMapper.insert(aiTask);
            log.warn("巡检异常，已自动创建 AI 任务 #{}: {}", aiTask.getId(), alertLevel);

            // 自动调用 Python Agent 进行分析
            try {
                Map<String, Object> result = pythonAgentClient.analyze(
                        aiTask.getId(), aiTask.getTaskType(),
                        aiTask.getPromptContent(), aiTask.getModelName());
                // 更新 AI 任务结果
                AiTaskRecord update = AiTaskRecord.builder()
                        .id(aiTask.getId())
                        .responseContent((String) result.get("responseContent"))
                        .executionMs(result.get("executionMs") instanceof Number n ? n.longValue() : null)
                        .tokenInput(result.get("tokenInput") instanceof Number n ? n.intValue() : null)
                        .tokenOutput(result.get("tokenOutput") instanceof Number n ? n.intValue() : null)
                        .status((String) result.get("status"))
                        .errorMessage((String) result.get("errorMessage"))
                        .build();
                aiTaskRecordMapper.updateResult(update);
                log.info("AI 分析完成: taskId={}, status={}", aiTask.getId(), result.get("status"));
            } catch (Exception e) {
                log.error("调用 Python Agent 失败: {}", e.getMessage());
                aiTaskRecordMapper.updateResult(AiTaskRecord.builder()
                        .id(aiTask.getId())
                        .status("FAIL")
                        .errorMessage("Agent 调用失败: " + e.getMessage())
                        .build());
            }
        }

        log.info("巡检完成: {}/{} | CPU:{}% IO:{}% 慢SQL:{}ms 告警:{}",
                dbHost, dbName, cpu, io, execMs, alertLevel);
    }

    /** 模拟生成一条有优化空间的 SQL */
    private String generateSampleSlowSql(String dbName) {
        String[] templates = {
                "SELECT * FROM " + dbName + ".orders o LEFT JOIN " + dbName + ".users u ON o.user_id = u.id " +
                        "WHERE o.create_time > '2025-01-01' ORDER BY o.total DESC",
                "SELECT o.*, (SELECT COUNT(*) FROM " + dbName + ".order_items oi WHERE oi.order_id = o.id) AS item_count " +
                        "FROM " + dbName + ".orders o WHERE o.status = 'pending'",
                "SELECT u.name, SUM(o.total) FROM " + dbName + ".users u, " + dbName + ".orders o " +
                        "WHERE u.id = o.user_id GROUP BY u.name HAVING SUM(o.total) > 1000",
        };
        return templates[RANDOM.nextInt(templates.length)];
    }

    /** 构造发送给 AI 的 Prompt */
    private String buildAiPrompt(DbMonitorRecord r) {
        return String.format(
                "【数据库巡检异常告警】\n" +
                        "数据库: %s/%s (%s)\n" +
                        "CPU: %s%% | IO: %s%% | 内存: %s%% | 连接数: %d\n" +
                        "慢SQL耗时: %dms | 扫描行数: %d | 返回行数: %d\n" +
                        "SQL文本: %s\n\n" +
                        "请分析上述SQL的性能问题，给出优化后的SQL和索引建议。",
                r.getDbHost(), r.getDbName(), r.getDbConnName(),
                r.getCpuUsagePct(), r.getIoUsagePct(), r.getMemoryUsagePct(), r.getConnectionsActive(),
                r.getExecutionTimeMs(), r.getRowsExamined(), r.getRowsSent(),
                r.getSlowSqlText()
        );
    }

    private BigDecimal randomPct(int min, int max) {
        int val = RANDOM.nextInt(max - min + 1) + min;
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP);
    }
}
