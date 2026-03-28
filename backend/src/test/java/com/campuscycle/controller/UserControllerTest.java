package com.campuscycle.controller;

import com.campuscycle.dto.UserDTO;
import com.campuscycle.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户控制器测试
 * 测试用户管理相关的API接口
 */
@WebMvcTest(UserController.class)
public class UserControllerTest extends BaseControllerTest {

	@MockBean
	private UserService userService;

	@Test
	@DisplayName("测试获取当前用户信息")
	public void testGetCurrentUser() throws Exception {
		UserDTO userDTO = createUserDTO();

		Mockito.when(userService.getUserById(1L)).thenReturn(userDTO);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/users/profile")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.id").value(1))
				.andExpect(jsonPath("$.data.username").value("testuser"));

		verify(userService).getUserById(1L);
	}

	@Test
	@DisplayName("测试更新用户信息")
	public void testUpdateUserProfile() throws Exception {
		UserDTO userDTO = createUserDTO();
		userDTO.setPhone("13900139000");

		Mockito.when(userService.updateUser(eq(1L), any(UserDTO.class))).thenReturn(userDTO);

		mockMvc.perform(MockMvcRequestBuilders.put("/api/users/profile")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(userDTO)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200));

		verify(userService).updateUser(eq(1L), any(UserDTO.class));
	}

	@Test
	@DisplayName("测试更新用户密码")
	public void testUpdatePassword() throws Exception {
		Mockito.doNothing().when(userService).updatePassword(1L, "oldPassword", "newPassword");

		mockMvc.perform(MockMvcRequestBuilders.put("/api/users/password")
				.param("oldPassword", "oldPassword")
				.param("newPassword", "newPassword")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200));

		verify(userService).updatePassword(1L, "oldPassword", "newPassword");
	}

	@Test
	@DisplayName("测试根据ID获取用户信息")
	public void testGetUserById() throws Exception {
		UserDTO userDTO = createUserDTO();

		Mockito.when(userService.getUserById(1L)).thenReturn(userDTO);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/users/1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.id").value(1))
				.andExpect(jsonPath("$.data.username").value("testuser"));

		verify(userService).getUserById(1L);
	}

	/**
	 * 创建测试用的用户DTO
	 */
	private UserDTO createUserDTO() {
		UserDTO dto = new UserDTO();
		dto.setId(1L);
		dto.setUsername("testuser");
		dto.setEmail("test@example.com");
		dto.setPhone("13800138000");
		dto.setStatus(1);
		return dto;
	}
}
