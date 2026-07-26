package com.itxqm.aidbmonitor.service.impl;

import com.itxqm.aidbmonitor.entity.AutoTask;
import com.itxqm.aidbmonitor.mapper.AutoTaskMapper;
import com.itxqm.aidbmonitor.service.AutoTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AutoTaskServiceImpl implements AutoTaskService {

    private final AutoTaskMapper autoTaskMapper;

    @Override
    public AutoTask getById(Long id) {
        return autoTaskMapper.selectById(id);
    }

    @Override
    public List<AutoTask> listAll() {
        return autoTaskMapper.selectAll();
    }

    @Override
    public List<AutoTask> listByStatus(String status) {
        return autoTaskMapper.selectByStatus(status);
    }

    @Override
    public AutoTask create(AutoTask task) {
        autoTaskMapper.insert(task);
        return task;
    }

    @Override
    public AutoTask update(AutoTask task) {
        autoTaskMapper.update(task);
        return autoTaskMapper.selectById(task.getId());
    }

    @Override
    public void enable(Long id) {
        autoTaskMapper.updateStatus(id, "ENABLED");
    }

    @Override
    public void disable(Long id) {
        autoTaskMapper.updateStatus(id, "DISABLED");
    }

    @Override
    public void delete(Long id) {
        autoTaskMapper.deleteById(id);
    }

    @Override
    public void recordRunResult(Long id, String result) {
        autoTaskMapper.updateRunResult(id, result);
    }
}
