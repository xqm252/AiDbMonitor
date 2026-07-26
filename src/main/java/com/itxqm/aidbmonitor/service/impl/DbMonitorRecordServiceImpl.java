package com.itxqm.aidbmonitor.service.impl;

import com.itxqm.aidbmonitor.entity.DbMonitorRecord;
import com.itxqm.aidbmonitor.mapper.DbMonitorRecordMapper;
import com.itxqm.aidbmonitor.service.DbMonitorRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DbMonitorRecordServiceImpl implements DbMonitorRecordService {

    private final DbMonitorRecordMapper dbMonitorRecordMapper;

    @Override
    public DbMonitorRecord getById(Long id) {
        return dbMonitorRecordMapper.selectById(id);
    }

    @Override
    public List<DbMonitorRecord> listRecent(int limit) {
        return dbMonitorRecordMapper.selectRecent(limit);
    }

    @Override
    public List<DbMonitorRecord> listByTimeRange(LocalDateTime start, LocalDateTime end) {
        return dbMonitorRecordMapper.selectByTimeRange(start, end);
    }

    @Override
    public List<DbMonitorRecord> listByAlertLevel(String alertLevel) {
        return dbMonitorRecordMapper.selectByAlertLevel(alertLevel);
    }

    @Override
    public DbMonitorRecord create(DbMonitorRecord record) {
        record.setCheckAt(LocalDateTime.now());
        dbMonitorRecordMapper.insert(record);
        return record;
    }
}
