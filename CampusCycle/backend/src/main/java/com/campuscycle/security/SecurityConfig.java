package com.campuscycle.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

/**
 * Spring Security配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * 认证管理器
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    
    /**
     * CORS配置
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*")); // 允许所有来源，使用allowedOriginPatterns替代allowedOrigins以支持通配符
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS")); // 允许所有HTTP方法
        configuration.setAllowedHeaders(Arrays.asList("*")); // 允许所有请求头
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type")); // 暴露响应头
        configuration.setAllowCredentials(true); // 允许携带凭证
        configuration.setMaxAge(3600L); // 预检请求缓存时间
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // 应用到所有路径，包括API和其他端点
        return source;
    }
    
    /**
     * 安全过滤链
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 启用CORS支持
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 关闭CSRF保护
                .csrf(csrf -> csrf.disable())
                // 不使用Session管理
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 配置权限控制
                .authorizeHttpRequests(auth -> auth
                        // 允许根路径匿名访问
                        .requestMatchers("/").permitAll()
                        // 允许匿名访问的接口
                        .requestMatchers("/api/auth/**").permitAll()
                        // 允许商品相关接口匿名访问
                        .requestMatchers("/api/products", "/api/products/{id}", "/api/products/category/{categoryId}", "/api/products/recognize-image").permitAll()
                        // 允许分类接口匿名访问
                        .requestMatchers("/api/categories").permitAll()
                        // 允许搜索接口匿名访问
                        .requestMatchers("/api/search/**").permitAll()
                        // 允许AI接口匿名访问
                        .requestMatchers("/api/ai/**").permitAll()
                        .requestMatchers("/api/chat").permitAll()
                        // 允许定价推荐接口匿名访问
                        .requestMatchers("/api/pricing/**").permitAll()
                        // 允许静态资源访问
                        .requestMatchers("/static/**", "/upload", "/upload/**", "/uploads", "/uploads/**", "/uploads/avatars/**").permitAll()
                        // 管理员接口需要ADMIN角色
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 其他接口需要认证
                        .anyRequest().authenticated());
        
        // 添加JWT认证过滤器
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}