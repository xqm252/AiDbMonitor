"""FastAPI 应用入口"""
import logging

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from .routers import agent

# 日志
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)

app = FastAPI(
    title="AiDbMonitor Python Agent",
    description="AI 智能分析代理：SQL优化 / 代码排错 / 文档生成",
    version="0.1.0",
)

# CORS：允许 Java 后端和前端开发服务器跨域访问
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(agent.router)


@app.get("/")
def root():
    return {"service": "AiDbMonitor Python Agent", "version": "0.1.0", "docs": "/docs"}
