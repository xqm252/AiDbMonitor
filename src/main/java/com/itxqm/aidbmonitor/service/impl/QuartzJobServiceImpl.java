package com.itxqm.aidbmonitor.service.impl;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.itxqm.aidbmonitor.entity.AutoTask;
import com.itxqm.aidbmonitor.mapper.AutoTaskMapper;
import com.itxqm.aidbmonitor.service.QuartzJobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuartzJobServiceImpl implements QuartzJobService {

    private final Scheduler scheduler;
    private final AutoTaskMapper autoTaskMapper;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** 应用启动完成后，自动从数据库加载所有启用的任务 */
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        loadAllEnabledJobs();
    }

    @Override
    public void loadAllEnabledJobs() {
        List<AutoTask> tasks = autoTaskMapper.selectByStatus("ENABLED");
        tasks.forEach(task -> {
            try {
                addJob(task);
            } catch (Exception e) {
                log.error("加载任务失败: {} ({}): {}", task.getTaskName(), task.getJobClass(), e.getMessage());
            }
        });
        log.info("已从数据库加载 {} 个定时任务", tasks.size());
    }

    @Override
    public void addJob(AutoTask task) {
        try {
            @SuppressWarnings("unchecked")
            Class<? extends org.quartz.Job> jobClass =
                    (Class<? extends org.quartz.Job>) Class.forName(task.getJobClass());

            JobKey jobKey = JobKey.jobKey(task.getTaskName(), task.getTaskGroup());
            TriggerKey triggerKey = TriggerKey.triggerKey(task.getTaskName(), task.getTaskGroup());

            // 如果已存在则先删除
            if (scheduler.checkExists(jobKey)) {
                scheduler.deleteJob(jobKey);
            }

            // 构建 JobDataMap，传入任务参数
            JobDataMap dataMap = new JobDataMap();
            dataMap.put("taskId", task.getId());
            dataMap.put("taskName", task.getTaskName());
            // 解析 paramsJson，将自定义参数注入 JobDataMap
            if (task.getParamsJson() != null && !task.getParamsJson().isBlank()) {
                try {
                    java.util.Map<String, Object> params = OBJECT_MAPPER.readValue(
                            task.getParamsJson(), new TypeReference<java.util.Map<String, Object>>() {});
                    params.forEach(dataMap::put);
                } catch (Exception e) {
                    log.warn("paramsJson 解析失败，跳过: {}", e.getMessage());
                }
            }

            JobDetail jobDetail = JobBuilder.newJob(jobClass)
                    .withIdentity(jobKey)
                    .withDescription(task.getDescription())
                    .usingJobData(dataMap)
                    .storeDurably()
                    .build();

            CronTrigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .withSchedule(CronScheduleBuilder.cronSchedule(task.getCronExpr())
                            .withMisfireHandlingInstructionDoNothing())
                    .build();

            scheduler.scheduleJob(jobDetail, trigger);
            log.info("已添加任务: {} [{}]", task.getTaskName(), task.getCronExpr());
        } catch (ClassNotFoundException e) {
            log.error("Job 类未找到: {}", task.getJobClass());
            throw new RuntimeException("Job 类未找到: " + task.getJobClass(), e);
        } catch (SchedulerException e) {
            log.error("注册任务失败: {}: {}", task.getTaskName(), e.getMessage());
            throw new RuntimeException("注册任务失败: " + task.getTaskName(), e);
        }
    }

    @Override
    public void removeJob(AutoTask task) {
        try {
            JobKey jobKey = JobKey.jobKey(task.getTaskName(), task.getTaskGroup());
            scheduler.deleteJob(jobKey);
            log.info("已移除任务: {}", task.getTaskName());
        } catch (SchedulerException e) {
            log.error("移除任务失败: {}: {}", task.getTaskName(), e.getMessage());
        }
    }

    @Override
    public void pauseJob(AutoTask task) {
        try {
            JobKey jobKey = JobKey.jobKey(task.getTaskName(), task.getTaskGroup());
            scheduler.pauseJob(jobKey);
            log.info("已暂停任务: {}", task.getTaskName());
        } catch (SchedulerException e) {
            log.error("暂停任务失败: {}: {}", task.getTaskName(), e.getMessage());
        }
    }

    @Override
    public void resumeJob(AutoTask task) {
        try {
            JobKey jobKey = JobKey.jobKey(task.getTaskName(), task.getTaskGroup());
            scheduler.resumeJob(jobKey);
            log.info("已恢复任务: {}", task.getTaskName());
        } catch (SchedulerException e) {
            log.error("恢复任务失败: {}: {}", task.getTaskName(), e.getMessage());
        }
    }

    @Override
    public void triggerNow(AutoTask task) {
        try {
            JobKey jobKey = JobKey.jobKey(task.getTaskName(), task.getTaskGroup());
            scheduler.triggerJob(jobKey);
            log.info("已手动触发任务: {}", task.getTaskName());
        } catch (SchedulerException e) {
            log.error("手动触发失败: {}: {}", task.getTaskName(), e.getMessage());
        }
    }
}
