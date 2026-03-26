package com.campuscycle.dto;

import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
public class LoginResponseDTO {
    private String token;
    private UserDTO user;
}
