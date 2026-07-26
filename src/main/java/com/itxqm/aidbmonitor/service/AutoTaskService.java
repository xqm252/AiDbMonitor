package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.AutoTask;

import java.util.List;

/**
 * 自动化任务配置 Service 接口
 */
public interface AutoTaskService {

    AutoTask getById(Long id);

    List<AutoTask> listAll();

    List<AutoTask> listByStatus(String status);

    AutoTask create(AutoTask task);

    AutoTask update(AutoTask task);

    void enable(Long id);

    void disable(Long id);

    void delete(Long id);

    void recordRunResult(Long id, String result);
}
