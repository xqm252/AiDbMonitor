package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.AutoTask;

/**
 * 动态 Quartz 任务调度 Service
 */
public interface QuartzJobService {

    /** 从 auto_task 表加载所有启用的任务并注册到调度器 */
    void loadAllEnabledJobs();

    /** 注册单个任务到调度器 */
    void addJob(AutoTask task);

    /** 从调度器移除任务 */
    void removeJob(AutoTask task);

    /** 暂停任务 */
    void pauseJob(AutoTask task);

    /** 恢复任务 */
    void resumeJob(AutoTask task);

    /** 立即触发一次 */
    void triggerNow(AutoTask task);
}
