package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.AutoTask;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 定时任务配置 Service 测试
 */
@SpringBootTest
class AutoTaskServiceTest {

    @Autowired
    private AutoTaskService autoTaskService;

    @Test
    @DisplayName("查询全部任务")
    void listAll() {
        var tasks = autoTaskService.listAll();
        assertNotNull(tasks);
        assertFalse(tasks.isEmpty());
    }

    @Test
    @DisplayName("根据ID查询任务")
    void getById() {
        AutoTask task = autoTaskService.getById(1L);
        assertNotNull(task);
        assertEquals("DB_INSPECT", task.getTaskType());
    }

    @Test
    @DisplayName("按状态查询启用的任务")
    void listByStatus() {
        var tasks = autoTaskService.listByStatus("ENABLED");
        assertNotNull(tasks);
        assertFalse(tasks.isEmpty());
        tasks.forEach(t -> assertEquals("ENABLED", t.getStatus()));
    }

    @Test
    @DisplayName("新增任务")
    void create() {
        AutoTask task = AutoTask.builder()
                .taskName("测试任务-" + System.currentTimeMillis())
                .taskGroup("TEST")
                .taskType("BACKUP")
                .cronExpr("0 0 2 * * ?")
                .jobClass("com.itxqm.aidbmonitor.job.DbInspectJob")
                .paramsJson("{\"key\":\"value\"}")
                .status("DISABLED")
                .description("测试用任务")
                .build();
        AutoTask created = autoTaskService.create(task);
        assertNotNull(created.getId());
        assertEquals("DISABLED", created.getStatus());

        // 清理
        autoTaskService.delete(created.getId());
    }

    @Test
    @DisplayName("启用和禁用任务")
    void enableAndDisable() {
        // 创建测试任务
        AutoTask task = AutoTask.builder()
                .taskName("启停测试-" + System.currentTimeMillis())
                .taskGroup("TEST")
                .taskType("BACKUP")
                .cronExpr("0 0 3 * * ?")
                .jobClass("com.itxqm.aidbmonitor.job.DbInspectJob")
                .status("DISABLED")
                .build();
        AutoTask created = autoTaskService.create(task);

        // 启用
        autoTaskService.enable(created.getId());
        assertEquals("ENABLED", autoTaskService.getById(created.getId()).getStatus());

        // 禁用
        autoTaskService.disable(created.getId());
        assertEquals("DISABLED", autoTaskService.getById(created.getId()).getStatus());

        // 清理
        autoTaskService.delete(created.getId());
    }

    @Test
    @DisplayName("记录运行结果")
    void recordRunResult() {
        AutoTask task = autoTaskService.getById(1L);
        assertNotNull(task);
        autoTaskService.recordRunResult(task.getId(), "SUCCESS");
        // 验证 last_result 已更新
        AutoTask updated = autoTaskService.getById(1L);
        assertEquals("SUCCESS", updated.getLastResult());
        assertNotNull(updated.getLastRunAt());
    }
}
