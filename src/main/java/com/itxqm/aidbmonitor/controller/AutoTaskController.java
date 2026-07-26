package com.itxqm.aidbmonitor.controller;

import com.itxqm.aidbmonitor.common.Result;
import com.itxqm.aidbmonitor.entity.AutoTask;
import com.itxqm.aidbmonitor.service.AutoTaskService;
import com.itxqm.aidbmonitor.service.QuartzJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 自动化定时任务配置接口
 */
@RestController
@RequestMapping("/api/auto-task")
@RequiredArgsConstructor
public class AutoTaskController {

    private final AutoTaskService autoTaskService;
    private final QuartzJobService quartzJobService;

    /** 任务列表 */
    @GetMapping
    public Result<List<AutoTask>> list() {
        return Result.ok(autoTaskService.listAll());
    }

    /** 任务详情 */
    @GetMapping("/{id}")
    public Result<AutoTask> get(@PathVariable Long id) {
        AutoTask task = autoTaskService.getById(id);
        return task != null ? Result.ok(task) : Result.fail(404, "任务不存在");
    }

    /** 新增任务（同时注册到 Quartz） */
    @PostMapping
    public Result<AutoTask> create(@RequestBody AutoTask task) {
        AutoTask created = autoTaskService.create(task);
        if ("ENABLED".equals(created.getStatus())) {
            quartzJobService.addJob(created);
        }
        return Result.ok(created);
    }

    /** 编辑任务 */
    @PutMapping("/{id}")
    public Result<AutoTask> update(@PathVariable Long id, @RequestBody AutoTask task) {
        task.setId(id);
        AutoTask old = autoTaskService.getById(id);
        AutoTask updated = autoTaskService.update(task);
        // 重新注册 Quartz 任务
        quartzJobService.removeJob(old);
        if ("ENABLED".equals(updated.getStatus())) {
            quartzJobService.addJob(updated);
        }
        return Result.ok(updated);
    }

    /** 立即执行一次 */
    @PostMapping("/{id}/trigger")
    public Result<Void> trigger(@PathVariable Long id) {
        AutoTask task = autoTaskService.getById(id);
        if (task != null) {
            quartzJobService.triggerNow(task);
        }
        return Result.ok();
    }

    /** 启用（注册到 Quartz） */
    @PutMapping("/{id}/enable")
    public Result<Void> enable(@PathVariable Long id) {
        autoTaskService.enable(id);
        AutoTask task = autoTaskService.getById(id);
        if (task != null) {
            quartzJobService.addJob(task);
        }
        return Result.ok();
    }

    /** 禁用（从 Quartz 移除） */
    @PutMapping("/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        autoTaskService.disable(id);
        AutoTask task = autoTaskService.getById(id);
        if (task != null) {
            quartzJobService.removeJob(task);
        }
        return Result.ok();
    }

    /** 删除（同时从 Quartz 移除） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        AutoTask task = autoTaskService.getById(id);
        if (task != null) {
            quartzJobService.removeJob(task);
        }
        autoTaskService.delete(id);
        return Result.ok();
    }
}
