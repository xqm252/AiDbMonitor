package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.DbMonitorRecord;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据库监控记录 Service 接口
 */
public interface DbMonitorRecordService {

    DbMonitorRecord getById(Long id);

    List<DbMonitorRecord> listRecent(int limit);

    List<DbMonitorRecord> listByTimeRange(LocalDateTime start, LocalDateTime end);

    /** 查询指定告警级别的记录 */
    List<DbMonitorRecord> listByAlertLevel(String alertLevel);

    DbMonitorRecord create(DbMonitorRecord record);
}
