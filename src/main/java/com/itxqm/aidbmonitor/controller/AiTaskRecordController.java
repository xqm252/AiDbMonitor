package com.itxqm.aidbmonitor.controller;

import com.itxqm.aidbmonitor.client.PythonAgentClient;
import com.itxqm.aidbmonitor.common.Result;
import com.itxqm.aidbmonitor.entity.AiTaskRecord;
import com.itxqm.aidbmonitor.service.AiTaskRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * AI 任务记录接口
 */
@RestController
@RequestMapping("/api/ai-task")
@RequiredArgsConstructor
public class AiTaskRecordController {

    private final AiTaskRecordService aiTaskRecordService;
    private final PythonAgentClient pythonAgentClient;

    /** 单条详情 */
    @GetMapping("/{id}")
    public Result<AiTaskRecord> get(@PathVariable Long id) {
        AiTaskRecord record = aiTaskRecordService.getById(id);
        return record != null ? Result.ok(record) : Result.fail(404, "记录不存在");
    }

    /** 最近 N 条记录 */
    @GetMapping("/recent")
    public Result<List<AiTaskRecord>> recent(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(aiTaskRecordService.listRecent(limit));
    }

    /** 按类型查询 */
    @GetMapping("/type/{taskType}")
    public Result<List<AiTaskRecord>> byType(@PathVariable String taskType) {
        return Result.ok(aiTaskRecordService.listByTaskType(taskType.toUpperCase()));
    }

    /** 按状态查询 */
    @GetMapping("/status/{status}")
    public Result<List<AiTaskRecord>> byStatus(@PathVariable String status) {
        return Result.ok(aiTaskRecordService.listByStatus(status.toUpperCase()));
    }

    /** 提交新任务（人工触发，同步调用 AI） */
    @PostMapping
    public Result<AiTaskRecord> submit(@RequestBody AiTaskRecord record) {
        // 1. 保存任务记录（PENDING）
        AiTaskRecord saved = aiTaskRecordService.create(record);

        // 2. 调用 Python Agent
        Map<String, Object> result = pythonAgentClient.analyze(
                saved.getId(), saved.getTaskType(),
                saved.getPromptContent(), saved.getModelName());

        // 3. 更新任务结果
        aiTaskRecordService.completeTask(
                saved.getId(),
                (String) result.get("responseContent"),
                result.get("executionMs") instanceof Number n ? n.longValue() : null,
                result.get("tokenInput") instanceof Number n ? n.intValue() : null,
                result.get("tokenOutput") instanceof Number n ? n.intValue() : null,
                (String) result.get("status"),
                (String) result.get("errorMessage")
        );

        // 4. 返回最新状态
        return Result.ok(aiTaskRecordService.getById(saved.getId()));
    }

    /** 任务完成回调（供 Python Agent 调用） */
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        aiTaskRecordService.completeTask(
                id,
                (String) body.get("responseContent"),
                body.get("executionMs") != null ? ((Number) body.get("executionMs")).longValue() : null,
                body.get("tokenInput") != null ? ((Number) body.get("tokenInput")).intValue() : null,
                body.get("tokenOutput") != null ? ((Number) body.get("tokenOutput")).intValue() : null,
                (String) body.getOrDefault("status", "SUCCESS"),
                (String) body.get("errorMessage")
        );
        return Result.ok();
    }
}
