package com.campuscycle.controller;

import com.campuscycle.entity.User;
import com.campuscycle.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户控制器测试
 */
@WebMvcTest(UserController.class)
public class UserControllerTest extends BaseControllerTest {

    @MockBean
    private UserService userService;

    @Test
    public void testGetAllUsers() throws Exception {
        List<User> users = new ArrayList<>();
        User user = new User();
        user.setId(1L);
        user.setUsername("test");
        users.add(user);

        Mockito.when(userService.getAllUsers(null, null, null)).thenReturn(users);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetUserStats() throws Exception {
        Map<String, Object> stats = Map.of(
                "totalUsers", 100,
                "todayNewUsers", 5,
                "activeUsers", 80,
                "disabledUsers", 20
        );

        Mockito.when(userService.getUserStats()).thenReturn(stats);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/users/stats")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
