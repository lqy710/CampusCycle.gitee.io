package com.campuscycle.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * JWT配置类
 */
@Configuration
public class JwtConfig {
    
    /**
     * JWT密钥
     */
    @Value("${jwt.secret}")
    private String secret;
    
    /**
     * JWT过期时间（毫秒）
     */
    @Value("${jwt.expiration}")
    private long expiration;
    
    /**
     * JWT令牌前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";
    
    /**
     * JWT令牌在请求头中的名称
     */
    private static final String HEADER_NAME = "Authorization";
    
    public String getSecret() {
        return secret;
    }
    
    public long getExpiration() {
        return expiration;
    }
    
    public static String getTokenPrefix() {
        return TOKEN_PREFIX;
    }
    
    public static String getHeaderName() {
        return HEADER_NAME;
    }
}