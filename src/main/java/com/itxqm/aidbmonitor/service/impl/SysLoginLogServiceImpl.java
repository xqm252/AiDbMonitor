package com.itxqm.aidbmonitor.service.impl;

import com.itxqm.aidbmonitor.entity.SysLoginLog;
import com.itxqm.aidbmonitor.mapper.SysLoginLogMapper;
import com.itxqm.aidbmonitor.service.SysLoginLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysLoginLogServiceImpl implements SysLoginLogService {

    private final SysLoginLogMapper sysLoginLogMapper;

    @Override
    public List<SysLoginLog> listByUserId(Long userId) {
        return sysLoginLogMapper.selectByUserId(userId);
    }

    @Override
    public List<SysLoginLog> listRecent(int limit) {
        return sysLoginLogMapper.selectRecent(limit);
    }
}
