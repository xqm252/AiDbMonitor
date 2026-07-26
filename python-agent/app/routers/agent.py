"""Agent 分析接口路由"""
import time
import logging
import httpx

from fastapi import APIRouter, HTTPException
from ..models.schemas import AnalyzeRequest, AnalyzeResponse, HealthResponse
from ..services.prompt_manager import build_prompt
from ..services.llm_client import call_llm
from ..config import settings

logger = logging.getLogger(__name__)
router = APIRouter(prefix="/api/agent", tags=["agent"])


@router.get("/health", response_model=HealthResponse)
def health():
    """健康检查 + 可用模型列表"""
    models = []
    if settings.CLAUDE_API_KEY and not settings.CLAUDE_API_KEY.startswith("sk-xxx"):
        models.append(settings.CLAUDE_MODEL)
    else:
        models.append(f"{settings.CLAUDE_MODEL} (未配置)")
    if settings.DEEPSEEK_API_KEY and not settings.DEEPSEEK_API_KEY.startswith("sk-xxx"):
        models.append(settings.DEEPSEEK_MODEL)
    else:
        models.append(f"{settings.DEEPSEEK_MODEL} (未配置)")
    return HealthResponse(status="ok", available_models=models)


@router.post("/analyze", response_model=AnalyzeResponse)
def analyze(req: AnalyzeRequest):
    """
    接收 Java 后端发来的分析请求，调用大模型并返回结果。

    Java 后端调用示例:
        POST /api/agent/analyze
        {
            "task_type": "SQL_OPTIMIZE",
            "prompt_content": "SELECT * FROM ...",
            "model_name": "claude-fable-5",
            "task_id": 1
        }
    """
    t0 = time.time()

    # 1. 套用 Prompt 模板
    try:
        system_prompt, user_prompt = build_prompt(req.task_type, req.prompt_content)
    except Exception as e:
        logger.error("Prompt 构建失败: %s", e)
        raise HTTPException(status_code=400, detail=f"不支持的 task_type: {req.task_type}")

    logger.info("收到分析请求: task_type=%s, model=%s, task_id=%s",
                req.task_type, req.model_name, req.task_id)

    # 2. 调用大模型
    result = call_llm(req.model_name, system_prompt, user_prompt)

    total_ms = int((time.time() - t0) * 1000)
    logger.info("分析完成: status=%s, elapsed=%dms", result["status"], total_ms)

    response = AnalyzeResponse(
        task_id=req.task_id,
        response_content=result["response"],
        execution_ms=result["execution_ms"],
        token_input=result["token_input"],
        token_output=result["token_output"],
        status=result["status"],
        error_message=result["error"],
    )

    # 3. 回调 Java 后端（异步通知结果）
    _callback_to_java(response)

    return response


def _callback_to_java(response: AnalyzeResponse):
    """将分析结果回传给 Java 后端"""
    if not response.task_id:
        return
    try:
        url = f"{settings.JAVA_BACKEND_URL.rstrip('/')}/api/ai-task/{response.task_id}/complete"
        with httpx.Client(timeout=10.0) as client:
            resp = client.put(url, json={
                "responseContent": response.response_content,
                "executionMs": response.execution_ms,
                "tokenInput": response.token_input,
                "tokenOutput": response.token_output,
                "status": response.status,
                "errorMessage": response.error_message,
            })
            if resp.status_code != 200:
                logger.warning("回调 Java 失败: HTTP %s %s", resp.status_code, resp.text[:200])
            else:
                logger.info("回调 Java 成功: task_id=%s", response.task_id)
    except Exception as e:
        logger.error("回调 Java 异常: %s", e)
