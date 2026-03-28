package com.campuscycle.controller;

import com.campuscycle.config.WebMvcConfig;
import com.campuscycle.entity.User;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.security.JwtAuthenticationFilter;
import com.campuscycle.security.SecurityConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * 控制器测试基础类
 * 提供通用的测试配置和辅助方法
 */
@WebMvcTest
@Import({SecurityConfig.class, WebMvcConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
public abstract class BaseControllerTest {

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected ObjectMapper objectMapper;

	@MockBean
	protected UserDetailsService userDetailsService;

	@MockBean
	protected UserRepository userRepository;

	@MockBean
	protected PasswordEncoder passwordEncoder;

	protected User testUser;

	@BeforeEach
	public void setUp() {
		testUser = createTestUser();
		mockUserDetailsService();
	}

	/**
	 * 创建测试用户
	 */
	protected User createTestUser() {
		User user = new User();
		user.setId(1L);
		user.setUsername("testuser");
		user.setPassword("encodedPassword");
		user.setEmail("test@example.com");
		user.setStatus(1);
		user.setRole("USER");
		return user;
	}

	/**
	 * 创建管理员用户
	 */
	protected User createAdminUser() {
		User user = new User();
		user.setId(2L);
		user.setUsername("admin");
		user.setPassword("encodedPassword");
		user.setEmail("admin@example.com");
		user.setStatus(1);
		user.setRole("ADMIN");
		return user;
	}

	/**
	 * 模拟 UserDetailsService 返回测试用户
	 */
	protected void mockUserDetailsService() {
		when(userDetailsService.loadUserByUsername(anyString())).thenReturn(
				org.springframework.security.core.userdetails.User
						.withUsername(testUser.getUsername())
						.password(testUser.getPassword())
						.roles("USER")
						.build()
		);
	}

	/**
	 * 模拟密码编码器
	 */
	protected void mockPasswordEncoder() {
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
	}
}
