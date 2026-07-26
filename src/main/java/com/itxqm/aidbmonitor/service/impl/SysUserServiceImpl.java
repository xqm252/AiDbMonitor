package com.itxqm.aidbmonitor.service.impl;

import com.itxqm.aidbmonitor.entity.SysLoginLog;
import com.itxqm.aidbmonitor.entity.SysUser;
import com.itxqm.aidbmonitor.mapper.SysLoginLogMapper;
import com.itxqm.aidbmonitor.mapper.SysUserMapper;
import com.itxqm.aidbmonitor.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysLoginLogMapper sysLoginLogMapper;

    @Override
    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Override
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public List<SysUser> listAll() {
        return sysUserMapper.selectAll();
    }

    @Override
    public SysUser create(SysUser user) {
        // 密码 MD5 加密存储（生产环境建议改为 BCrypt）
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public SysUser update(SysUser user) {
        sysUserMapper.update(user);
        return sysUserMapper.selectById(user.getId());
    }

    @Override
    public void delete(Long id) {
        sysUserMapper.deleteById(id);
    }

    @Override
    @Transactional
    public SysUser login(String username, String rawPassword, String loginIp) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null || user.getStatus() == 0) {
            // 记录登录失败日志
            SysLoginLog log = SysLoginLog.builder()
                    .userId(user != null ? user.getId() : 0L)
                    .username(username)
                    .loginIp(loginIp)
                    .result("FAIL")
                    .failReason(user == null ? "账号不存在" : "账号已禁用")
                    .build();
            sysLoginLogMapper.insert(log);
            return null;
        }

        String md5 = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
        if (!md5.equalsIgnoreCase(user.getPassword())) {
            SysLoginLog log = SysLoginLog.builder()
                    .userId(user.getId())
                    .username(username)
                    .loginIp(loginIp)
                    .result("FAIL")
                    .failReason("密码错误")
                    .build();
            sysLoginLogMapper.insert(log);
            return null;
        }

        // 更新登录信息
        sysUserMapper.updateLoginInfo(user.getId(), loginIp);

        // 记录登录成功日志
        SysLoginLog log = SysLoginLog.builder()
                .userId(user.getId())
                .username(username)
                .loginIp(loginIp)
                .result("SUCCESS")
                .build();
        sysLoginLogMapper.insert(log);

        return sysUserMapper.selectById(user.getId());
    }
}
