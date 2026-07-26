package com.itxqm.aidbmonitor.mapper;

import com.itxqm.aidbmonitor.entity.DbMonitorRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * db_monitor_record 表 Mapper
 */
@Mapper
public interface DbMonitorRecordMapper {

    @Select("SELECT id, db_conn_name, db_host, db_port, db_name, slow_sql_text, slow_sql_md5, " +
            "execution_time_ms, lock_time_ms, rows_examined, rows_sent, explain_result, " +
            "cpu_usage_pct, io_usage_pct, memory_usage_pct, connections_active, " +
            "alert_level, alert_message, check_at, create_at " +
            "FROM db_monitor_record WHERE id = #{id}")
    DbMonitorRecord selectById(@Param("id") Long id);

    @Select("SELECT id, db_conn_name, db_host, db_port, db_name, slow_sql_text, slow_sql_md5, " +
            "execution_time_ms, lock_time_ms, rows_examined, rows_sent, explain_result, " +
            "cpu_usage_pct, io_usage_pct, memory_usage_pct, connections_active, " +
            "alert_level, alert_message, check_at, create_at " +
            "FROM db_monitor_record ORDER BY check_at DESC LIMIT #{limit}")
    List<DbMonitorRecord> selectRecent(@Param("limit") int limit);

    @Select("SELECT id, db_conn_name, db_host, db_port, db_name, slow_sql_text, slow_sql_md5, " +
            "execution_time_ms, lock_time_ms, rows_examined, rows_sent, explain_result, " +
            "cpu_usage_pct, io_usage_pct, memory_usage_pct, connections_active, " +
            "alert_level, alert_message, check_at, create_at " +
            "FROM db_monitor_record WHERE check_at BETWEEN #{start} AND #{end} ORDER BY check_at")
    List<DbMonitorRecord> selectByTimeRange(@Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    @Select("SELECT id, db_conn_name, db_host, db_port, db_name, slow_sql_text, slow_sql_md5, " +
            "execution_time_ms, lock_time_ms, rows_examined, rows_sent, explain_result, " +
            "cpu_usage_pct, io_usage_pct, memory_usage_pct, connections_active, " +
            "alert_level, alert_message, check_at, create_at " +
            "FROM db_monitor_record WHERE alert_level = #{alertLevel} ORDER BY check_at DESC")
    List<DbMonitorRecord> selectByAlertLevel(@Param("alertLevel") String alertLevel);

    @Insert("INSERT INTO db_monitor_record (db_conn_name, db_host, db_port, db_name, " +
            "slow_sql_text, slow_sql_md5, execution_time_ms, lock_time_ms, " +
            "rows_examined, rows_sent, explain_result, cpu_usage_pct, io_usage_pct, " +
            "memory_usage_pct, connections_active, alert_level, alert_message, check_at) " +
            "VALUES (#{dbConnName}, #{dbHost}, #{dbPort}, #{dbName}, " +
            "#{slowSqlText}, #{slowSqlMd5}, #{executionTimeMs}, #{lockTimeMs}, " +
            "#{rowsExamined}, #{rowsSent}, #{explainResult}, #{cpuUsagePct}, #{ioUsagePct}, " +
            "#{memoryUsagePct}, #{connectionsActive}, #{alertLevel}, #{alertMessage}, #{checkAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DbMonitorRecord record);
}
