================================================================
  AiDbMonitor — AI驱动数据库智能运维平台
================================================================

【项目简介】
一套给开发和运维用的数据库智能管理后台。自动监控数据库状态，
发现异常自动调用 AI 分析问题，给出 SQL 优化、Bug 修复方案；
页面可视化管理定时任务，自动生成接口文档。


【技术栈】
  Java 17 + Spring Boot 4.0.7 + MyBatis + Quartz + MySQL 8.0
  Python 3.13 + FastAPI + httpx
  Vue 3 (CDN) + HTML/CSS/JS


================================================================
  项目结构
================================================================

AiDbMonitor/
│
├── sql/
│   └── schema.sql                      建库建表 + 初始化数据
│
├── src/main/java/com/itxqm/aidbmonitor/
│   ├── AiDbMonitorApplication.java     启动入口
│   │
│   ├── common/
│   │   └── Result.java                 统一API响应体 {code, message, data}
│   │
│   ├── config/
│   │   └── QuartzConfig.java            Quartz调度器配置
│   │
│   ├── entity/                         实体层 — 对应数据库5张表
│   │   ├── SysUser.java
│   │   ├── SysLoginLog.java
│   │   ├── DbMonitorRecord.java
│   │   ├── AiTaskRecord.java
│   │   └── AutoTask.java
│   │
│   ├── mapper/                         数据访问层 — MyBatis注解SQL
│   │   ├── SysUserMapper.java
│   │   ├── SysLoginLogMapper.java
│   │   ├── DbMonitorRecordMapper.java
│   │   ├── AiTaskRecordMapper.java
│   │   └── AutoTaskMapper.java
│   │
│   ├── service/                        业务逻辑层
│   │   ├── SysUserService.java
│   │   ├── SysLoginLogService.java
│   │   ├── DbMonitorRecordService.java
│   │   ├── AiTaskRecordService.java
│   │   ├── AutoTaskService.java
│   │   ├── QuartzJobService.java
│   │   └── impl/
│   │       ├── SysUserServiceImpl.java       登录验证 + 密码MD5
│   │       ├── SysLoginLogServiceImpl.java
│   │       ├── DbMonitorRecordServiceImpl.java
│   │       ├── AiTaskRecordServiceImpl.java
│   │       ├── AutoTaskServiceImpl.java
│   │       └── QuartzJobServiceImpl.java     动态Job注册+启动加载
│   │
│   ├── controller/                     REST接口层
│   │   ├── AuthController.java              登录
│   │   ├── SysUserController.java           用户CRUD
│   │   ├── DbMonitorRecordController.java   监控记录
│   │   ├── AiTaskRecordController.java      AI任务
│   │   └── AutoTaskController.java          定时任务管理
│   │
│   ├── client/
│   │   └── PythonAgentClient.java       调用Python Agent的HTTP客户端
│   │
│   └── job/
│       └── DbInspectJob.java             数据库自动巡检Quartz Job
│
├── src/main/resources/
│   ├── application.properties           数据源 + MyBatis + Agent配置
│   └── static/                          前端Vue3 SPA
│       ├── index.html                   5个页面标签
│       ├── css/style.css
│       └── js/app.js
│
├── src/test/java/com/itxqm/aidbmonitor/
│   ├── AiDbMonitorApplicationTests.java
│   └── service/
│       ├── SysUserServiceTest.java       7个测试
│       ├── DbMonitorRecordServiceTest.java 5个测试
│       └── AutoTaskServiceTest.java      6个测试
│
├── python-agent/                        Python AI Agent 微服务
│   ├── .env                             API Key配置(不提交)
│   ├── .env.example                     API Key模板(提交)
│   ├── requirements.txt                 依赖清单
│   ├── run.py                           启动入口
│   └── app/
│       ├── main.py                       FastAPI应用 + CORS
│       ├── config.py                     多模型配置
│       ├── models/
│       │   └── schemas.py                Pydantic请求/响应模型
│       ├── routers/
│       │   └── agent.py                  /api/agent/analyze路由
│       └── services/
│           ├── prompt_manager.py         4套Prompt模板
│           └── llm_client.py             大模型API调用 + Mock模式
│
├── pom.xml
├── CLAUDE.md
├── 启动说明.txt
└── readme.txt                          本文件


================================================================
  数据库设计 — 5张核心业务表
================================================================

【1. sys_user 系统用户表】
  ┌──────────────┬──────────────┬────────────────────────┐
  │ 字段          │ 类型          │ 说明                    │
  ├──────────────┼──────────────┼────────────────────────┤
  │ id           │ BIGINT       │ 主键, 自增              │
  │ username     │ VARCHAR(64)  │ 登录账号, 唯一索引       │
  │ password     │ VARCHAR(256) │ 加密后的密码(MD5)        │
  │ real_name    │ VARCHAR(64)  │ 真实姓名                │
  │ email        │ VARCHAR(128) │ 邮箱                    │
  │ phone        │ VARCHAR(32)  │ 手机号                  │
  │ role         │ VARCHAR(32)  │ 角色: admin / intern    │
  │ status       │ TINYINT      │ 1-启用 0-禁用           │
  │ last_login_ip│ VARCHAR(64)  │ 最后登录IP              │
  │ last_login_at│ DATETIME     │ 最后登录时间            │
  │ create_at    │ DATETIME     │ 创建时间                │
  │ update_at    │ DATETIME     │ 更新时间, 自动更新      │
  └──────────────┴──────────────┴────────────────────────┘

【2. sys_login_log 登录日志表】
  ┌──────────────┬───────────────┬────────────────────────┐
  │ 字段          │ 类型           │ 说明                    │
  ├──────────────┼───────────────┼────────────────────────┤
  │ id           │ BIGINT        │ 主键, 自增              │
  │ user_id      │ BIGINT        │ 关联用户ID, 索引        │
  │ username     │ VARCHAR(64)   │ 登录账号(冗余)          │
  │ login_ip     │ VARCHAR(64)   │ 登录IP                  │
  │ login_at     │ DATETIME      │ 登录时间                │
  │ result       │ VARCHAR(16)   │ SUCCESS / FAIL          │
  │ fail_reason  │ VARCHAR(256)  │ 失败原因                │
  └──────────────┴───────────────┴────────────────────────┘

【3. db_monitor_record 数据库监控巡检记录表】
  ┌──────────────────┬───────────────┬──────────────────────┐
  │ 字段              │ 类型           │ 说明                  │
  ├──────────────────┼───────────────┼──────────────────────┤
  │ id               │ BIGINT        │ 主键, 自增            │
  │ db_conn_name     │ VARCHAR(128)  │ 数据库连接别名        │
  │ db_host          │ VARCHAR(128)  │ 数据库主机IP          │
  │ db_port          │ INT           │ 端口, 默认3306        │
  │ db_name          │ VARCHAR(128)  │ 数据库名              │
  │ slow_sql_text    │ TEXT          │ 慢SQL原文             │
  │ slow_sql_md5     │ VARCHAR(64)   │ 慢SQL指纹(MD5)       │
  │ execution_time_ms│ BIGINT        │ SQL执行耗时(ms)       │
  │ lock_time_ms     │ BIGINT        │ 锁等待时间(ms)        │
  │ rows_examined    │ BIGINT        │ 扫描行数              │
  │ rows_sent        │ BIGINT        │ 返回行数              │
  │ explain_result   │ TEXT          │ EXPLAIN结果(JSON)     │
  │ cpu_usage_pct    │ DECIMAL(5,2)  │ CPU使用率(%)          │
  │ io_usage_pct     │ DECIMAL(5,2)  │ IO使用率(%)           │
  │ memory_usage_pct │ DECIMAL(5,2)  │ 内存使用率(%)         │
  │ connections_active│ INT          │ 活跃连接数            │
  │ alert_level      │ VARCHAR(16)   │ INFO/WARN/CRITICAL    │
  │ alert_message    │ VARCHAR(512)  │ 告警内容摘要          │
  │ check_at         │ DATETIME      │ 巡检时间点            │
  │ create_at        │ DATETIME      │ 创建时间              │
  └──────────────────┴───────────────┴──────────────────────┘

【4. ai_task_record AI任务记录表】
  ┌──────────────────┬────────────────┬──────────────────────┐
  │ 字段              │ 类型            │ 说明                  │
  ├──────────────────┼────────────────┼──────────────────────┤
  │ id               │ BIGINT         │ 主键, 自增            │
  │ task_type        │ VARCHAR(32)    │ SQL_OPTIMIZE/         │
  │                  │                │ CODE_DEBUG/           │
  │                  │                │ CODE_REVIEW/          │
  │                  │                │ DOC_GENERATE          │
  │ prompt_content   │ MEDIUMTEXT     │ 发送给AI的Prompt      │
  │ response_content │ MEDIUMTEXT     │ AI返回的结果          │
  │ model_name       │ VARCHAR(64)    │ 模型名: claude-fable-5│
  │ execution_ms     │ BIGINT         │ 调用耗时(ms)          │
  │ token_input      │ INT            │ 输入Token数           │
  │ token_output     │ INT            │ 输出Token数           │
  │ status           │ VARCHAR(16)    │ PENDING/SUCCESS/FAIL  │
  │ error_message    │ VARCHAR(1024)  │ 失败原因              │
  │ source_type      │ VARCHAR(32)    │ MANUAL人工 / AUTO巡检 │
  │ source_ref_id    │ BIGINT         │ 关联监控记录ID        │
  │ create_at        │ DATETIME       │ 创建时间              │
  │ complete_at      │ DATETIME       │ 完成时间              │
  └──────────────────┴────────────────┴──────────────────────┘

【5. auto_task 自动化定时任务配置表】
  ┌──────────────┬──────────────┬──────────────────────────┐
  │ 字段          │ 类型          │ 说明                      │
  ├──────────────┼──────────────┼──────────────────────────┤
  │ id           │ BIGINT       │ 主键, 自增                │
  │ task_name    │ VARCHAR(128) │ 任务名称, (name+group)唯一│
  │ task_group   │ VARCHAR(128) │ 任务分组                  │
  │ task_type    │ VARCHAR(64)  │ DB_INSPECT/DATA_SYNC/...│
  │ cron_expr    │ VARCHAR(64)  │ Cron表达式                │
  │ job_class    │ VARCHAR(256) │ Quartz Job实现类全限定名   │
  │ params_json  │ TEXT         │ 任务参数(JSON)             │
  │ status       │ VARCHAR(16)  │ ENABLED / DISABLED        │
  │ description  │ VARCHAR(512) │ 任务描述                  │
  │ last_run_at  │ DATETIME     │ 上次执行时间              │
  │ last_result  │ VARCHAR(32)  │ 上次执行结果 SUCCESS/FAIL  │
  │ next_fire_at │ DATETIME     │ 下次触发时间              │
  │ create_at    │ DATETIME     │ 创建时间                  │
  │ update_at    │ DATETIME     │ 更新时间, 自动更新        │
  └──────────────┴──────────────┴──────────────────────────┘


================================================================
  数据流架构
================================================================

  前端(Vue3) ──→ Java后端(8080) ──→ Python Agent(8000) ──→ AI大模型
                    │                                         │
                    │                                         │
              MySQL(3306)                            Claude / DeepSeek
              ai_db_monitor

  定时巡检流程:
    Quartz触发 DbInspectJob → 采集指标 → db_monitor_record入库
    → 告警时自动创建ai_task → 调用Python Agent → AI分析 → 结果回写


================================================================
  关于本项目数据库
================================================================

  ai_db_monitor 存储的是【监控数据】和【AI分析结果】，不存储业务数据。
  慢SQL中引用的 orders、users、order_items 等表属于被监控的业务数据库，
  不在本项目范围内。本项目作为监控平台，对被监控库只读不写。
