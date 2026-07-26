package com.itxqm.aidbmonitor.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 调用 Python AI Agent 的 HTTP 客户端
 */
@Slf4j
@Component
public class PythonAgentClient {

    private final RestTemplate restTemplate;
    private final String agentBaseUrl;

    public PythonAgentClient(
            @Value("${agent.python.url:http://localhost:8000}") String agentBaseUrl) {
        this.agentBaseUrl = agentBaseUrl;
        this.restTemplate = new RestTemplate();
    }

    /**
     * 调用 Agent 分析接口

     * @param taskId        关联的 ai_task_record.id
     * @param taskType      任务类型
     * @param promptContent 原始内容
     * @param modelName     模型名
     * @return Agent 返回的结果 Map，包含 responseContent, executionMs, tokenInput, tokenOutput, status, errorMessage
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> analyze(Long taskId, String taskType,
                                        String promptContent, String modelName) {
        String url = agentBaseUrl + "/api/agent/analyze";
        log.info("调用 Python Agent: url={}, taskType={}, model={}", url, taskType, modelName);

        Map<String, Object> requestBody = Map.of(
                "taskId", taskId != null ? taskId : 0,
                "taskType", taskType,
                "promptContent", promptContent,
                "modelName", modelName
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            Map<String, Object> response = restTemplate.postForObject(url, entity, Map.class);
            log.info("Python Agent 返回: status={}, elapsed={}ms",
                    response != null ? response.get("status") : "null",
                    response != null ? response.get("executionMs") : 0);
            return response;
        } catch (Exception e) {
            log.error("调用 Python Agent 失败: {}", e.getMessage());
            return Map.of(
                    "taskId", taskId,
                    "responseContent", "Agent 调用失败: " + e.getMessage(),
                    "executionMs", 0,
                    "tokenInput", 0,
                    "tokenOutput", 0,
                    "status", "FAIL",
                    "errorMessage", e.getMessage()
            );
        }
    }

    /**
     * 健康检查
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> health() {
        try {
            return restTemplate.getForObject(agentBaseUrl + "/api/agent/health", Map.class);
        } catch (Exception e) {
            return Map.of("status", "unreachable", "error", e.getMessage());
        }
    }
}
