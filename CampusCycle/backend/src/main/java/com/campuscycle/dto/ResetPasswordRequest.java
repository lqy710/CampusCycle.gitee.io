package com.campuscycle.dto;

import lombok.Data;

/**
 * 重置密码请求
 */
@Data
public class ResetPasswordRequest {
    private String email;
    private String code;
    private String newPassword;
}