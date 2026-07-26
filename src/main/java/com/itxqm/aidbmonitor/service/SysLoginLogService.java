package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.SysLoginLog;

import java.util.List;

/**
 * 登录日志 Service 接口
 */
public interface SysLoginLogService {

    List<SysLoginLog> listByUserId(Long userId);

    List<SysLoginLog> listRecent(int limit);
}
