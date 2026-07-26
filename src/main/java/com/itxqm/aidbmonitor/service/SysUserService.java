package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.SysUser;

import java.util.List;

/**
 * 用户管理 Service 接口
 */
public interface SysUserService {

    SysUser getById(Long id);

    SysUser getByUsername(String username);

    List<SysUser> listAll();

    SysUser create(SysUser user);

    SysUser update(SysUser user);

    void delete(Long id);

    /** 登录验证：成功返回用户信息，失败返回 null */
    SysUser login(String username, String rawPassword, String loginIp);
}
