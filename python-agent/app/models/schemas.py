"""Pydantic 请求/响应模型"""
from typing import Optional
from pydantic import BaseModel, Field


class AnalyzeRequest(BaseModel):
    """Java 后端发来的分析请求"""
    task_type: str = Field(..., description="任务类型: SQL_OPTIMIZE / CODE_DEBUG / CODE_REVIEW / DOC_GENERATE")
    prompt_content: str = Field(..., description="原始内容（SQL文本/报错堆栈/代码片段）")
    model_name: str = Field(default="claude-fable-5", description="模型名称")
    task_id: Optional[int] = Field(default=None, description="关联的 ai_task_record.id")


class AnalyzeResponse(BaseModel):
    """返回给 Java 后端的分析结果"""
    task_id: Optional[int] = Field(default=None)
    response_content: str = Field(default="", description="AI 返回的分析结果")
    execution_ms: int = Field(default=0, description="调用耗时(ms)")
    token_input: Optional[int] = Field(default=None)
    token_output: Optional[int] = Field(default=None)
    status: str = Field(default="SUCCESS", description="SUCCESS / FAIL / TIMEOUT")
    error_message: Optional[str] = Field(default=None)


class HealthResponse(BaseModel):
    status: str = "ok"
    available_models: list[str] = []
