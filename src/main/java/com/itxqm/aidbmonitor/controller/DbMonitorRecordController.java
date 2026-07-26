package com.itxqm.aidbmonitor.controller;

import com.itxqm.aidbmonitor.common.Result;
import com.itxqm.aidbmonitor.entity.DbMonitorRecord;
import com.itxqm.aidbmonitor.service.DbMonitorRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据库监控记录接口
 */
@RestController
@RequestMapping("/api/monitor")
@RequiredArgsConstructor
public class DbMonitorRecordController {

    private final DbMonitorRecordService dbMonitorRecordService;

    /** 单条详情 */
    @GetMapping("/{id}")
    public Result<DbMonitorRecord> get(@PathVariable Long id) {
        DbMonitorRecord record = dbMonitorRecordService.getById(id);
        return record != null ? Result.ok(record) : Result.fail(404, "记录不存在");
    }

    /** 最近 N 条监控记录（默认 20） */
    @GetMapping("/recent")
    public Result<List<DbMonitorRecord>> recent(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(dbMonitorRecordService.listRecent(limit));
    }

    /** 按时间范围查询 */
    @GetMapping("/range")
    public Result<List<DbMonitorRecord>> range(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return Result.ok(dbMonitorRecordService.listByTimeRange(start, end));
    }

    /** 按告警级别查询 */
    @GetMapping("/alerts")
    public Result<List<DbMonitorRecord>> alerts(@RequestParam(defaultValue = "CRITICAL") String level) {
        return Result.ok(dbMonitorRecordService.listByAlertLevel(level));
    }

    /** 新增监控记录（供 Agent 回调或手动录入） */
    @PostMapping
    public Result<DbMonitorRecord> create(@RequestBody DbMonitorRecord record) {
        return Result.ok(dbMonitorRecordService.create(record));
    }
}
