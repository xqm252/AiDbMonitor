package com.itxqm.aidbmonitor.mapper;

import com.itxqm.aidbmonitor.entity.AiTaskRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * ai_task_record 表 Mapper
 */
@Mapper
public interface AiTaskRecordMapper {

    @Select("SELECT id, task_type, prompt_content, response_content, model_name, " +
            "execution_ms, token_input, token_output, status, error_message, " +
            "source_type, source_ref_id, create_at, complete_at " +
            "FROM ai_task_record WHERE id = #{id}")
    AiTaskRecord selectById(@Param("id") Long id);

    @Select("SELECT id, task_type, prompt_content, response_content, model_name, " +
            "execution_ms, token_input, token_output, status, error_message, " +
            "source_type, source_ref_id, create_at, complete_at " +
            "FROM ai_task_record ORDER BY create_at DESC LIMIT #{limit}")
    List<AiTaskRecord> selectRecent(@Param("limit") int limit);

    @Select("SELECT id, task_type, prompt_content, response_content, model_name, " +
            "execution_ms, token_input, token_output, status, error_message, " +
            "source_type, source_ref_id, create_at, complete_at " +
            "FROM ai_task_record WHERE task_type = #{taskType} ORDER BY create_at DESC")
    List<AiTaskRecord> selectByTaskType(@Param("taskType") String taskType);

    @Select("SELECT id, task_type, prompt_content, response_content, model_name, " +
            "execution_ms, token_input, token_output, status, error_message, " +
            "source_type, source_ref_id, create_at, complete_at " +
            "FROM ai_task_record WHERE status = #{status} ORDER BY create_at")
    List<AiTaskRecord> selectByStatus(@Param("status") String status);

    @Insert("INSERT INTO ai_task_record (task_type, prompt_content, model_name, " +
            "source_type, source_ref_id) " +
            "VALUES (#{taskType}, #{promptContent}, #{modelName}, " +
            "#{sourceType}, #{sourceRefId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AiTaskRecord record);

    @Update("UPDATE ai_task_record SET response_content = #{responseContent}, " +
            "execution_ms = #{executionMs}, token_input = #{tokenInput}, " +
            "token_output = #{tokenOutput}, status = #{status}, " +
            "error_message = #{errorMessage}, complete_at = NOW() " +
            "WHERE id = #{id}")
    int updateResult(AiTaskRecord record);
}
