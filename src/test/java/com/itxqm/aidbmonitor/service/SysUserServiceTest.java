package com.itxqm.aidbmonitor.service;

import com.itxqm.aidbmonitor.entity.SysUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户管理 Service 测试
 */
@SpringBootTest
class SysUserServiceTest {

    @Autowired
    private SysUserService sysUserService;

    @Test
    @DisplayName("根据用户名查询用户")
    void getByUsername() {
        SysUser user = sysUserService.getByUsername("admin");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("admin", user.getRole());
    }

    @Test
    @DisplayName("查询用户列表")
    void listAll() {
        assertFalse(sysUserService.listAll().isEmpty());
    }

    @Test
    @DisplayName("根据ID查询用户")
    void getById() {
        SysUser user = sysUserService.getById(1L);
        assertNotNull(user);
    }

    @Test
    @DisplayName("查询不存在的用户返回 null")
    void getByIdNotFound() {
        assertNull(sysUserService.getById(9999L));
    }

    @Test
    @DisplayName("登录 — 正确密码")
    void loginSuccess() {
        SysUser user = sysUserService.login("admin", "admin123", "127.0.0.1");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertNotNull(user.getPassword()); // Service 层保留密码，Controller 层负责清除
    }

    @Test
    @DisplayName("登录 — 错误密码")
    void loginFailWrongPassword() {
        SysUser user = sysUserService.login("admin", "wrongpassword", "127.0.0.1");
        assertNull(user);
    }

    @Test
    @DisplayName("登录 — 不存在的用户")
    void loginFailUserNotFound() {
        SysUser user = sysUserService.login("nonexistent", "admin123", "127.0.0.1");
        assertNull(user);
    }
}
