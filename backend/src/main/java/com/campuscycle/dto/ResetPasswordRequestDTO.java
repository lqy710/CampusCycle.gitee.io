package com.campuscycle.dto;

import lombok.Data;

/**
 * 重置密码请求DTO
 */
@Data
public class ResetPasswordRequestDTO {
    private String email;
    private String code;
    private String newPassword;
}
