package com.itxqm.aidbmonitor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI 任务调用记录实体，对应 ai_task_record 表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTaskRecord {

    private Long id;
    private String taskType;
    private String promptContent;
    private String responseContent;
    private String modelName;
    private Long executionMs;
    private Integer tokenInput;
    private Integer tokenOutput;
    private String status;
    private String errorMessage;
    private String sourceType;
    private Long sourceRefId;
    private LocalDateTime createAt;
    private LocalDateTime completeAt;
}
