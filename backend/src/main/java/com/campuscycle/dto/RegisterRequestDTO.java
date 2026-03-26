package com.campuscycle.dto;

import lombok.Data;

/**
 * 注册请求DTO
 */
@Data
public class RegisterRequestDTO {
    private String username;
    private String password;
    private String email;
    private String phone;
    private String code;
}
