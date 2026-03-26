package com.campuscycle.controller;

import com.campuscycle.config.WebMvcConfig;
import com.campuscycle.security.JwtAuthenticationFilter;
import com.campuscycle.security.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 控制器测试基础类
 */
@WebMvcTest
@Import({SecurityConfig.class, WebMvcConfig.class, JwtAuthenticationFilter.class})
public abstract class BaseControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockBean
    protected UserDetailsService userDetailsService;

    @BeforeEach
    public void setUp() {
        // 测试前的基础设置
    }
}
