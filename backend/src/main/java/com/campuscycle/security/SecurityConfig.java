package com.campuscycle.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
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
     * WebSecurityCustomizer - 完全忽略静态资源路径
     */
    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers("/static/**", "/upload/**", "/uploads/**");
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
                        // 允许静态资源访问（必须放在前面，优先级最高）
                        .requestMatchers("/static/**", "/upload/**", "/uploads/**", "/uploads/avatars/**").permitAll()
                        // 允许匿名访问的接口
                        .requestMatchers("/api/auth/**").permitAll()
                        // 允许商品相关接口匿名访问
                        .requestMatchers("/api/products", "/api/products/{id}", "/api/products/category/{categoryId}", "/api/products/recognize-image", "/api/products/filter", "/api/campuses").permitAll()
                        // 允许虚拟试穿相关接口匿名访问
                        .requestMatchers("/api/try-on/**", "/api/product-models/**").permitAll()
                        // 允许分类接口匿名访问
                        .requestMatchers("/api/categories").permitAll()
                        // 允许搜索接口匿名访问
                        .requestMatchers("/api/search/**").permitAll()
                        // 允许推荐接口匿名访问
                        .requestMatchers("/api/recommend/**").permitAll()
                        // 允许AI接口匿名访问
                        .requestMatchers("/api/ai/**").permitAll()
                        .requestMatchers("/api/chat/**").permitAll()
                        // 允许活动相关接口匿名访问
                        .requestMatchers("/api/activities/**").permitAll()
                        // 允许定价推荐接口匿名访问
                        .requestMatchers("/api/pricing/**").permitAll()
                        // 允许信用接口匿名访问
                        .requestMatchers("/api/credit/**").permitAll()
                        // 允许关注接口匿名访问
                        .requestMatchers("/api/follows/**").permitAll()
                        // 允许评价接口匿名访问
                        .requestMatchers("/api/reviews/**").permitAll()
                        // 允许文件上传接口
                        .requestMatchers("/api/files/**").permitAll()
                        // 允许 Swagger API 文档
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/doc.html", "/webjars/**").permitAll()
                        // 允许 actuator 端点（健康检查等）
                        .requestMatchers("/actuator/**").permitAll()
                        // 允许导出接口匿名访问
                        .requestMatchers("/api/admin/transactions/export").permitAll()
                        .requestMatchers("/api/admin/users/export").permitAll()
                        .requestMatchers("/api/admin/reports/generate").permitAll()
                        .requestMatchers("/api/admin/products/export").permitAll()
                        .requestMatchers("/api/admin/system/export").permitAll()
                        // 暂时允许所有管理员接口匿名访问，用于测试
                        .requestMatchers("/api/admin/**").permitAll()
                        // 允许统计接口匿名访问
                        .requestMatchers("/api/statistics/**").permitAll()
                        // 允许WebSocket端点匿名访问（认证通过STOMP connectHeaders传递）
                        .requestMatchers("/ws/chat/**").permitAll()
                        // 允许在线状态API访问
                        .requestMatchers("/api/online/**").permitAll()
                        // 其他接口需要认证
                        .anyRequest().authenticated());
        
        // 添加JWT认证过滤器
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}