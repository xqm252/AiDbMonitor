package com.itxqm.aidbmonitor.controller;

import com.itxqm.aidbmonitor.common.Result;
import com.itxqm.aidbmonitor.entity.SysUser;
import com.itxqm.aidbmonitor.service.SysUserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录认证接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;

    /** 登录 */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestParam String username,
                                  @RequestParam String password,
                                  HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        SysUser user = sysUserService.login(username, password, ip);
        if (user == null) {
            return Result.fail(401, "账号或密码错误");
        }
        // 返回前隐藏密码
        user.setPassword(null);
        return Result.ok("登录成功", user);
    }
}
