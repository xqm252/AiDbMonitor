package com.itxqm.aidbmonitor.controller;

import com.itxqm.aidbmonitor.common.Result;
import com.itxqm.aidbmonitor.entity.SysUser;
import com.itxqm.aidbmonitor.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户管理接口
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    /** 用户列表 */
    @GetMapping
    public Result<List<SysUser>> list() {
        List<SysUser> users = sysUserService.listAll();
        users.forEach(u -> u.setPassword(null));
        return Result.ok(users);
    }

    /** 用户详情 */
    @GetMapping("/{id}")
    public Result<SysUser> get(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user == null) {
            return Result.fail(404, "用户不存在");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    /** 新增用户 */
    @PostMapping
    public Result<SysUser> create(@RequestBody SysUser user) {
        return Result.ok(sysUserService.create(user));
    }

    /** 编辑用户 */
    @PutMapping("/{id}")
    public Result<SysUser> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        return Result.ok(sysUserService.update(user));
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.ok();
    }
}
