package com.itxqm.aidbmonitor.mapper;

import com.itxqm.aidbmonitor.entity.AutoTask;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * auto_task 表 Mapper
 */
@Mapper
public interface AutoTaskMapper {

    @Select("SELECT id, task_name, task_group, task_type, cron_expr, job_class, " +
            "params_json, status, description, last_run_at, last_result, " +
            "next_fire_at, create_at, update_at " +
            "FROM auto_task WHERE id = #{id}")
    AutoTask selectById(@Param("id") Long id);

    @Select("SELECT id, task_name, task_group, task_type, cron_expr, job_class, " +
            "params_json, status, description, last_run_at, last_result, " +
            "next_fire_at, create_at, update_at " +
            "FROM auto_task ORDER BY id DESC")
    List<AutoTask> selectAll();

    @Select("SELECT id, task_name, task_group, task_type, cron_expr, job_class, " +
            "params_json, status, description, last_run_at, last_result, " +
            "next_fire_at, create_at, update_at " +
            "FROM auto_task WHERE status = #{status}")
    List<AutoTask> selectByStatus(@Param("status") String status);

    @Insert("INSERT INTO auto_task (task_name, task_group, task_type, cron_expr, job_class, " +
            "params_json, description) " +
            "VALUES (#{taskName}, #{taskGroup}, #{taskType}, #{cronExpr}, #{jobClass}, " +
            "#{paramsJson}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AutoTask task);

    @Update("UPDATE auto_task SET task_name = #{taskName}, task_group = #{taskGroup}, " +
            "task_type = #{taskType}, cron_expr = #{cronExpr}, job_class = #{jobClass}, " +
            "params_json = #{paramsJson}, status = #{status}, description = #{description} " +
            "WHERE id = #{id}")
    int update(AutoTask task);

    @Update("UPDATE auto_task SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE auto_task SET last_run_at = NOW(), last_result = #{result} WHERE id = #{id}")
    int updateRunResult(@Param("id") Long id, @Param("result") String result);

    @Delete("DELETE FROM auto_task WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
