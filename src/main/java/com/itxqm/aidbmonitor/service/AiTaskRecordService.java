package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.AiTaskRecord;

import java.util.List;

/**
 * AI 任务记录 Service 接口
 */
public interface AiTaskRecordService {

    AiTaskRecord getById(Long id);

    List<AiTaskRecord> listRecent(int limit);

    List<AiTaskRecord> listByTaskType(String taskType);

    List<AiTaskRecord> listByStatus(String status);

    /** 创建 AI 任务（待处理状态） */
    AiTaskRecord create(AiTaskRecord record);

    /** 更新 AI 任务执行结果 */
    void completeTask(Long id, String responseContent, Long executionMs,
                      Integer tokenInput, Integer tokenOutput,
                      String status, String errorMessage);
}
