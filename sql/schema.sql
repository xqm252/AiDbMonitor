-- ============================================================
-- AiDbMonitor 数据库初始化建表脚本
-- 目标库名：ai_db_monitor（请在执行前手动创建）
-- ============================================================

CREATE DATABASE IF NOT EXISTS ai_db_monitor
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE ai_db_monitor;

-- -----------------------------------------------------------
-- 1. 用户表 sys_user
--    记录系统账号、角色权限、登录状态
-- -----------------------------------------------------------
CREATE TABLE sys_user
(
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password      VARCHAR(256) NOT NULL COMMENT '加密后的密码',
    real_name     VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
    email         VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    phone         VARCHAR(32)  DEFAULT NULL COMMENT '手机号',
    role          VARCHAR(32)  NOT NULL DEFAULT 'intern' COMMENT '角色: admin-管理员 / intern-普通实习生',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1-启用 0-禁用',
    last_login_ip VARCHAR(64)  DEFAULT NULL COMMENT '最后登录IP',
    last_login_at DATETIME     DEFAULT NULL COMMENT '最后登录时间',
    create_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_role (role),
    KEY idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='系统用户表';

-- -----------------------------------------------------------
-- 2. 登录日志表 sys_login_log
--    审计每次登录行为，独立于用户表便于追溯
-- -----------------------------------------------------------
CREATE TABLE sys_login_log
(
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '关联用户ID',
    username    VARCHAR(64)       DEFAULT NULL COMMENT '登录账号（冗余便于查询）',
    login_ip    VARCHAR(64)       DEFAULT NULL COMMENT '登录IP',
    login_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    result      VARCHAR(16)       DEFAULT 'SUCCESS' COMMENT '登录结果: SUCCESS / FAIL',
    fail_reason VARCHAR(256)      DEFAULT NULL COMMENT '失败原因',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_login_at (login_at),
    KEY idx_result (result)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='登录日志表';

-- -----------------------------------------------------------
-- 3. 数据库监控记录表 db_monitor_record
--    存储巡检记录、慢SQL信息、性能指标，是演示SQL优化的核心表
-- -----------------------------------------------------------
CREATE TABLE db_monitor_record
(
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    db_conn_name      VARCHAR(128)  NOT NULL COMMENT '数据库连接名称/别名',
    db_host           VARCHAR(128)  NOT NULL COMMENT '数据库主机IP',
    db_port           INT           NOT NULL DEFAULT 3306 COMMENT '数据库端口',
    db_name           VARCHAR(128)  NOT NULL COMMENT '数据库名',
    slow_sql_text     TEXT          DEFAULT NULL COMMENT '慢SQL原文（预留字段，用于SQL优化演示）',
    slow_sql_md5      VARCHAR(64)   DEFAULT NULL COMMENT '慢SQL的MD5指纹，用于聚合统计',
    execution_time_ms BIGINT        DEFAULT NULL COMMENT 'SQL执行耗时(ms)',
    lock_time_ms      BIGINT        DEFAULT NULL COMMENT '锁等待时间(ms)',
    rows_examined     BIGINT        DEFAULT NULL COMMENT '扫描行数',
    rows_sent         BIGINT        DEFAULT NULL COMMENT '返回行数',
    explain_result    TEXT          DEFAULT NULL COMMENT 'EXPLAIN分析结果(JSON)',
    cpu_usage_pct     DECIMAL(5, 2) DEFAULT NULL COMMENT 'CPU使用率(%)',
    io_usage_pct      DECIMAL(5, 2) DEFAULT NULL COMMENT 'IO使用率(%)',
    memory_usage_pct  DECIMAL(5, 2) DEFAULT NULL COMMENT '内存使用率(%)',
    connections_active INT          DEFAULT NULL COMMENT '当前活跃连接数',
    alert_level       VARCHAR(16)   DEFAULT 'INFO' COMMENT '告警级别: INFO / WARN / CRITICAL',
    alert_message     VARCHAR(512)  DEFAULT NULL COMMENT '告警内容摘要',
    check_at          DATETIME      NOT NULL COMMENT '巡检时间点',
    create_at         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_check_at (check_at),
    KEY idx_alert_level (alert_level),
    KEY idx_db_conn (db_conn_name, db_name),
    KEY idx_slow_sql_md5 (slow_sql_md5),
    KEY idx_execution_time (execution_time_ms DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='数据库监控巡检记录表';

-- -----------------------------------------------------------
-- 4. AI 任务记录表 ai_task_record
--    记录每次调用大模型的请求、响应与耗时，支持溯源和成本统计
-- -----------------------------------------------------------
CREATE TABLE ai_task_record
(
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    task_type        VARCHAR(32)  NOT NULL COMMENT '任务类型: SQL_OPTIMIZE / CODE_DEBUG / CODE_REVIEW / DOC_GENERATE',
    prompt_content   MEDIUMTEXT   NOT NULL COMMENT '发送给大模型的Prompt内容',
    response_content MEDIUMTEXT   DEFAULT NULL COMMENT '大模型返回的原始结果',
    model_name       VARCHAR(64)  DEFAULT NULL COMMENT '使用的模型名称，如 claude-fable-5 / deepseek-v4',
    execution_ms     BIGINT       DEFAULT NULL COMMENT '调用耗时(ms)',
    token_input      INT          DEFAULT NULL COMMENT '输入Token数',
    token_output     INT          DEFAULT NULL COMMENT '输出Token数',
    status           VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING / SUCCESS / FAIL / TIMEOUT',
    error_message    VARCHAR(1024) DEFAULT NULL COMMENT '失败原因',
    source_type      VARCHAR(32)  DEFAULT 'MANUAL' COMMENT '触发来源: MANUAL-人工提交 / AUTO-巡检自动触发',
    source_ref_id    BIGINT       DEFAULT NULL COMMENT '关联来源记录ID（如db_monitor_record.id）',
    create_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    complete_at      DATETIME     DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (id),
    KEY idx_task_type (task_type),
    KEY idx_status (status),
    KEY idx_create_at (create_at),
    KEY idx_source_ref (source_type, source_ref_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='AI任务调用记录表';

-- -----------------------------------------------------------
-- 5. 自动化任务配置表 auto_task
--    存储定时任务配置，配合Quartz动态管理Job
-- -----------------------------------------------------------
CREATE TABLE auto_task
(
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    task_name     VARCHAR(128) NOT NULL COMMENT '任务名称',
    task_group    VARCHAR(128) NOT NULL DEFAULT 'DEFAULT' COMMENT '任务分组',
    task_type     VARCHAR(64)  NOT NULL COMMENT '任务类型: DB_INSPECT / DATA_SYNC / DOC_GENERATE / BACKUP',
    cron_expr     VARCHAR(64)  NOT NULL COMMENT 'Cron表达式',
    job_class     VARCHAR(256) NOT NULL COMMENT 'Quartz Job实现类全限定名',
    params_json   TEXT         DEFAULT NULL COMMENT '任务参数(JSON格式)',
    status        VARCHAR(16)  NOT NULL DEFAULT 'ENABLED' COMMENT '状态: ENABLED / DISABLED',
    description   VARCHAR(512) DEFAULT NULL COMMENT '任务描述',
    last_run_at   DATETIME     DEFAULT NULL COMMENT '上次执行时间',
    last_result   VARCHAR(32)  DEFAULT NULL COMMENT '上次执行结果: SUCCESS / FAIL',
    next_fire_at  DATETIME     DEFAULT NULL COMMENT '下次触发时间',
    create_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_task_name_group (task_name, task_group),
    KEY idx_status (status),
    KEY idx_task_type (task_type),
    KEY idx_next_fire_at (next_fire_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='自动化定时任务配置表';

-- -----------------------------------------------------------
-- 初始化管理员账号（密码 admin123 的 BCrypt 密文，实际使用时请替换）
-- -----------------------------------------------------------
INSERT INTO sys_user (username, password, real_name, role, email)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', 'admin',
        'admin@example.com');
