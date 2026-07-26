package com.itxqm.aidbmonitor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 自动化定时任务配置实体，对应 auto_task 表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AutoTask {

    private Long id;
    private String taskName;
    private String taskGroup;
    private String taskType;
    private String cronExpr;
    private String jobClass;
    private String paramsJson;
    private String status;
    private String description;
    private LocalDateTime lastRunAt;
    private String lastResult;
    private LocalDateTime nextFireAt;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
