package com.itxqm.aidbmonitor.service.impl;

import com.itxqm.aidbmonitor.entity.AiTaskRecord;
import com.itxqm.aidbmonitor.mapper.AiTaskRecordMapper;
import com.itxqm.aidbmonitor.service.AiTaskRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiTaskRecordServiceImpl implements AiTaskRecordService {

    private final AiTaskRecordMapper aiTaskRecordMapper;

    @Override
    public AiTaskRecord getById(Long id) {
        return aiTaskRecordMapper.selectById(id);
    }

    @Override
    public List<AiTaskRecord> listRecent(int limit) {
        return aiTaskRecordMapper.selectRecent(limit);
    }

    @Override
    public List<AiTaskRecord> listByTaskType(String taskType) {
        return aiTaskRecordMapper.selectByTaskType(taskType);
    }

    @Override
    public List<AiTaskRecord> listByStatus(String status) {
        return aiTaskRecordMapper.selectByStatus(status);
    }

    @Override
    public AiTaskRecord create(AiTaskRecord record) {
        aiTaskRecordMapper.insert(record);
        return record;
    }

    @Override
    public void completeTask(Long id, String responseContent, Long executionMs,
                             Integer tokenInput, Integer tokenOutput,
                             String status, String errorMessage) {
        AiTaskRecord record = AiTaskRecord.builder()
                .id(id)
                .responseContent(responseContent)
                .executionMs(executionMs)
                .tokenInput(tokenInput)
                .tokenOutput(tokenOutput)
                .status(status)
                .errorMessage(errorMessage)
                .build();
        aiTaskRecordMapper.updateResult(record);
    }
}
