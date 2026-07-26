package com.itxqm.aidbmonitor.mapper;

import com.itxqm.aidbmonitor.entity.SysUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * sys_user 表 Mapper
 */
@Mapper
public interface SysUserMapper {

    @Select("SELECT id, username, password, real_name, email, phone, role, status, " +
            "last_login_ip, last_login_at, create_at, update_at " +
            "FROM sys_user WHERE id = #{id}")
    SysUser selectById(@Param("id") Long id);

    @Select("SELECT id, username, password, real_name, email, phone, role, status, " +
            "last_login_ip, last_login_at, create_at, update_at " +
            "FROM sys_user WHERE username = #{username}")
    SysUser selectByUsername(@Param("username") String username);

    @Select("SELECT id, username, password, real_name, email, phone, role, status, " +
            "last_login_ip, last_login_at, create_at, update_at " +
            "FROM sys_user ORDER BY id DESC")
    List<SysUser> selectAll();

    @Insert("INSERT INTO sys_user (username, password, real_name, email, phone, role, status) " +
            "VALUES (#{username}, #{password}, #{realName}, #{email}, #{phone}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Update("UPDATE sys_user SET username = #{username}, password = #{password}, " +
            "real_name = #{realName}, email = #{email}, phone = #{phone}, role = #{role}, " +
            "status = #{status} WHERE id = #{id}")
    int update(SysUser user);

    @Update("UPDATE sys_user SET last_login_ip = #{ip}, last_login_at = NOW() WHERE id = #{id}")
    int updateLoginInfo(@Param("id") Long id, @Param("ip") String ip);

    @Delete("DELETE FROM sys_user WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
