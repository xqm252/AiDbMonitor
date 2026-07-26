"""
大模型 API 客户端
- 支持 Claude 原生 API
- 支持 DeepSeek（兼容 Claude 接口格式）
- 超时重试 + 上下文管理
"""
import time
import logging
from typing import Optional

import httpx
from ..config import settings

logger = logging.getLogger(__name__)

# 超时配置（毫秒）
REQUEST_TIMEOUT = 120_000   # 单次请求超时
MAX_RETRIES = 2             # 最大重试次数


def call_llm(
    model_name: str,
    system_prompt: str,
    user_prompt: str,
) -> dict:
    """
    调用大模型 API，返回统一结构

    Args:
        model_name: 模型名，如 claude-fable-5 / deepseek-v4-pro
        system_prompt: 系统提示词
        user_prompt: 用户提示词

    Returns:
        {
            "response": str,            # AI 返回内容
            "execution_ms": int,        # 耗时
            "token_input": int | None,
            "token_output": int | None,
            "status": "SUCCESS" | "FAIL" | "TIMEOUT",
            "error": str | None
        }
    """
    # 判断模型来源
    if "deepseek" in model_name.lower() or "ds" in model_name.lower():
        api_key = settings.DEEPSEEK_API_KEY
        base_url = settings.DEEPSEEK_BASE_URL
        model = settings.DEEPSEEK_MODEL
    else:
        api_key = settings.CLAUDE_API_KEY
        base_url = settings.CLAUDE_BASE_URL
        model = settings.CLAUDE_MODEL

    if not api_key or "xxx" in api_key:
        return _mock_response(model_name, system_prompt, user_prompt)

    return _call_claude_api(api_key, base_url, model, system_prompt, user_prompt)


def _call_claude_api(
    api_key: str,
    base_url: str,
    model: str,
    system_prompt: str,
    user_prompt: str,
) -> dict:
    """通过 Anthropic Messages API 调用 Claude 模型

    DeepSeek 兼容此接口格式，统一使用。
    """
    last_error: Optional[str] = None
    url = f"{base_url.rstrip('/')}/v1/messages"

    for attempt in range(MAX_RETRIES + 1):
        t0 = time.time()
        try:
            with httpx.Client(timeout=REQUEST_TIMEOUT / 1000.0) as client:
                resp = client.post(
                    url,
                    headers={
                        "x-api-key": api_key,
                        "anthropic-version": "2023-06-01",
                        "content-type": "application/json",
                    },
                    json={
                        "model": model,
                        "max_tokens": 4096,
                        "system": system_prompt,
                        "messages": [
                            {"role": "user", "content": user_prompt}
                        ],
                    },
                )
            elapsed_ms = int((time.time() - t0) * 1000)

            if resp.status_code == 200:
                data = resp.json()
                content_blocks = data.get("content", [])
                text = "".join(
                    b.get("text", "") for b in content_blocks if b.get("type") == "text"
                )
                usage = data.get("usage", {})
                return {
                    "response": text,
                    "execution_ms": elapsed_ms,
                    "token_input": usage.get("input_tokens"),
                    "token_output": usage.get("output_tokens"),
                    "status": "SUCCESS",
                    "error": None,
                }
            else:
                last_error = f"HTTP {resp.status_code}: {resp.text[:500]}"
                logger.warning("API 调用失败 (attempt %d/%d): %s", attempt + 1, MAX_RETRIES + 1, last_error)

        except httpx.TimeoutException:
            last_error = "请求超时"
            logger.warning("API 调用超时 (attempt %d/%d)", attempt + 1, MAX_RETRIES + 1)
        except Exception as e:
            last_error = str(e)
            logger.error("API 调用异常: %s", e)

        # 重试等待
        if attempt < MAX_RETRIES:
            time.sleep(2 ** attempt)

    return {
        "response": "",
        "execution_ms": 0,
        "token_input": None,
        "token_output": None,
        "status": "FAIL" if "超时" not in (last_error or "") else "TIMEOUT",
        "error": last_error,
    }


def _mock_response(model_name: str, system_prompt: str, user_prompt: str) -> dict:
    """
    Mock 模式：未配置真实 API Key 时返回模拟结果，方便前后端联调。
    """
    import time as _time
    t0 = _time.time()
    _time.sleep(0.5)  # 模拟网络延迟

    mock_text = (
        f"[Mock 模式 - 未配置真实 API Key]\n\n"
        f"模型: {model_name}\n"
        f"System Prompt 长度: {len(system_prompt)} 字符\n"
        f"User Prompt:\n---\n{user_prompt[:500]}\n---\n\n"
        f"> 请在 .env 文件中配置 CLAUDE_API_KEY 或 DEEPSEEK_API_KEY 以启用真实调用。\n"
        f"> 真实调用时，此处将返回 AI 生成的分析结果。"
    )

    return {
        "response": mock_text,
        "execution_ms": int((_time.time() - t0) * 1000),
        "token_input": None,
        "token_output": None,
        "status": "SUCCESS",
        "error": None,
    }
