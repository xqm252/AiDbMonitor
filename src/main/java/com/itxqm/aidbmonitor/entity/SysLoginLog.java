package com.itxqm.aidbmonitor.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 登录日志实体，对应 sys_login_log 表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLoginLog {

    private Long id;
    private Long userId;
    private String username;
    private String loginIp;
    private LocalDateTime loginAt;
    private String result;
    private String failReason;
}
