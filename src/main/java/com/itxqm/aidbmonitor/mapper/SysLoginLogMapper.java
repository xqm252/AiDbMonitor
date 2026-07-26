package com.itxqm.aidbmonitor.mapper;

import com.itxqm.aidbmonitor.entity.SysLoginLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * sys_login_log 表 Mapper
 */
@Mapper
public interface SysLoginLogMapper {

    @Select("SELECT id, user_id, username, login_ip, login_at, result, fail_reason " +
            "FROM sys_login_log WHERE id = #{id}")
    SysLoginLog selectById(@Param("id") Long id);

    @Select("SELECT id, user_id, username, login_ip, login_at, result, fail_reason " +
            "FROM sys_login_log WHERE user_id = #{userId} ORDER BY login_at DESC")
    List<SysLoginLog> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT id, user_id, username, login_ip, login_at, result, fail_reason " +
            "FROM sys_login_log ORDER BY login_at DESC LIMIT #{limit}")
    List<SysLoginLog> selectRecent(@Param("limit") int limit);

    @Insert("INSERT INTO sys_login_log (user_id, username, login_ip, result, fail_reason) " +
            "VALUES (#{userId}, #{username}, #{loginIp}, #{result}, #{failReason})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysLoginLog log);
}
