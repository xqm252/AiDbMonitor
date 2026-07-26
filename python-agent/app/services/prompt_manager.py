"""Prompt 模板管理：内置 4 套工程化提示词模板"""

# 模板配置：每个 task_type 对应一个 system + user 模板
TEMPLATES = {
    "SQL_OPTIMIZE": {
        "system": (
            "你是一名资深 DBA 和 SQL 优化专家。你的任务是对用户提供的 SQL 进行深度分析，"
            "输出内容包括：\n"
            "1. 原 SQL 存在的性能问题（扫描行数、索引缺失、锁竞争等）\n"
            "2. 优化后的 SQL 语句（确保等价语义）\n"
            "3. 推荐的索引方案（给出完整的 CREATE INDEX 语句）\n"
            "4. 预估优化效果\n"
            "请用中文回答，格式清晰。"
        ),
        "user_prefix": "请分析并优化以下 SQL：\n\n"
    },
    "CODE_DEBUG": {
        "system": (
            "你是一名资深 Java/Python 开发工程师，擅长分析程序报错和异常堆栈。"
            "你的任务是对用户提供的报错信息进行深度排查，输出内容包括：\n"
            "1. 错误根因分析\n"
            "2. 修复方案说明\n"
            "3. 修复后的完整代码（如有必要）\n"
            "4. 预防建议\n"
            "请用中文回答。"
        ),
        "user_prefix": "请分析以下报错信息：\n\n"
    },
    "CODE_REVIEW": {
        "system": (
            "你是一名资深代码审查专家。请对用户提供的代码片段进行 review，"
            "从以下维度给出建议：\n"
            "1. 逻辑正确性\n"
            "2. 性能优化空间\n"
            "3. 安全风险（SQL注入、XSS等）\n"
            "4. 代码可读性与最佳实践\n"
            "请用中文回答，每个维度用 ★★★/★★☆/★☆☆ 打分。"
        ),
        "user_prefix": "请 review 以下代码：\n\n"
    },
    "DOC_GENERATE": {
        "system": (
            "你是一名技术文档撰写专家。请根据用户提供的接口信息或代码，"
            "生成一份标准的接口文档，包含：\n"
            "1. 接口路径与方法\n"
            "2. 请求参数说明（名称、类型、必填、说明）\n"
            "3. 响应示例（JSON格式）\n"
            "4. 错误码说明\n"
            "请输出为 Markdown 格式。"
        ),
        "user_prefix": "请为以下接口生成文档：\n\n"
    }
}

# 默认模板（未匹配到 task_type 时使用）
DEFAULT_TEMPLATE = {
    "system": "你是一个智能编程助手，请用中文回答用户的问题。",
    "user_prefix": ""
}


def build_prompt(task_type: str, prompt_content: str) -> tuple[str, str]:
    """
    根据任务类型套用 Prompt 模板

    Returns:
        (system_prompt, user_prompt)
    """
    tpl = TEMPLATES.get(task_type.upper(), DEFAULT_TEMPLATE)
    system_prompt = tpl["system"]
    user_prompt = tpl["user_prefix"] + prompt_content
    return system_prompt, user_prompt
