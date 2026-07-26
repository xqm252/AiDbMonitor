# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build and run tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=SysUserServiceTest

# Build only (skip tests)
./mvnw compile

# Run the application
./mvnw spring-boot:run

# Python Agent
cd python-agent && pip install -r requirements.txt && python run.py
```

## Architecture

**AiDbMonitor** — AI-assisted database operations management platform. Monitors databases, surfaces slow queries, auto-calls AI for SQL optimization/bug fixing, and presents results through a web UI.

### Three-Tier Stack

| Tier | Tech | Port |
|------|------|------|
| Frontend | Vue 3 CDN (static/ in Spring Boot) | 8080 |
| Backend | Java 17, Spring Boot 4.0.7, MyBatis, Quartz | 8080 |
| AI Agent | Python 3.13, FastAPI, httpx | 8000 |
| Database | MySQL 8.0 | 3306 |

### Key Dependencies & Notes

- **Spring Boot 4.0.x** migrates Jackson from `com.fasterxml.jackson` to `tools.jackson` — use `tools.jackson.databind.ObjectMapper`
- **MyBatis** (not MyBatis-Plus) — `mybatis.configuration.map-underscore-to-camel-case=true` enabled so DB column `db_conn_name` maps to Java field `dbConnName`
- **Lombok 1.18.46** — compatible with JDK 17, use `@Data`, `@Slf4j`, `@Builder`, `@RequiredArgsConstructor`
- **Quartz** — job classes implement `org.quartz.Job`; `QuartzJobServiceImpl` loads ENABLED tasks from `auto_task` table on startup
- **MySQL Connector 9.x** — `characterEncoding` must be `UTF-8` not `utf8mb4`
- **Password** — uses MD5 (for demo; production should use BCrypt)

### Package Convention

```
com.itxqm.aidbmonitor/
  entity/       — MyBatis entities (Lombok @Data + @Builder)
  mapper/       — MyBatis @Mapper interfaces (annotation-based SQL)
  service/      — interfaces
  service/impl/ — implementations (@Service, @RequiredArgsConstructor)
  controller/   — @RestController, returns Result<T>
  job/          — Quartz Job implementations
  client/       — HTTP client for Python Agent
  config/       — @Configuration classes
  common/       — Result<T> unified response
```

### Auto-Inspection Flow

```
Quartz triggers DbInspectJob
  → simulates CPU/IO/memory metrics
  → inserts db_monitor_record
  → if alert (WARN/CRITICAL):
      → inserts ai_task_record (PENDING)
      → calls PythonAgentClient.analyze() synchronously
      → updates ai_task_record with AI result
```

### Python Agent

| File | Purpose |
|------|---------|
| `app/main.py` | FastAPI app, CORS |
| `app/config.py` | API keys from `.env` |
| `app/models/schemas.py` | AnalyzeRequest/Response Pydantic models |
| `app/routers/agent.py` | `/api/agent/analyze` + `/api/agent/health` |
| `app/services/prompt_manager.py` | 4 prompt templates (SQL_OPTIMIZE, CODE_DEBUG, CODE_REVIEW, DOC_GENERATE) |
| `app/services/llm_client.py` | Claude/DeepSeek API calls with retry; mock mode when API key contains "xxx" |

### Frontend (static/)

Single Vue 3 SPA with 5 tabs: Dashboard, Database Monitor, AI Workbench, Task Scheduler, Documents. No build tools — served directly by Spring Boot from `src/main/resources/static/`.

### Docs

- `readme.txt` — full project structure + table schemas
- `接口文档.md` — all REST API endpoints
- `启动说明.txt` — how to start/stop services
- `sql/schema.sql` — DDL + seed data
