package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.LoginRequestDTO;
import com.campuscycle.dto.LoginResponseDTO;
import com.campuscycle.dto.RegisterRequestDTO;
import com.campuscycle.dto.UserDTO;
import com.campuscycle.entity.User;
import com.campuscycle.entity.UserCredit;
import com.campuscycle.repository.*;
import com.campuscycle.service.impl.UserServiceImpl;
import com.campuscycle.utils.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务层测试
 * 测试用户管理的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private UserCreditRepository userCreditRepository;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private ReviewRepository reviewRepository;

	@Mock
	private FollowService followService;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtUtils jwtUtils;

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private CreditRecordRepository creditRecordRepository;

	@Mock
	private SearchHistoryRepository searchHistoryRepository;

	@Mock
	private NotificationRepository notificationRepository;

	@Mock
	private CartItemRepository cartItemRepository;

	@Mock
	private FavoriteRepository favoriteRepository;

	@Mock
	private MessageRepository messageRepository;

	@Mock
	private TransactionRepository transactionRepository;

	@Mock
	private FollowRepository followRepository;

	@InjectMocks
	private UserServiceImpl userService;

	private User testUser;
	private RegisterRequestDTO registerRequest;
	private LoginRequestDTO loginRequest;

	@BeforeEach
	public void setUp() {
		testUser = createTestUser();
		registerRequest = createRegisterRequest();
		loginRequest = createLoginRequest();
	}

	@Test
	@DisplayName("测试用户注册 - 成功")
	public void testRegister_Success() {
		when(userRepository.existsByUsername(anyString())).thenReturn(false);
		when(userRepository.existsByEmail(anyString())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		when(userRepository.save(any(User.class))).thenReturn(testUser);
		when(userCreditRepository.save(any(UserCredit.class))).thenReturn(new UserCredit());

		UserDTO result = userService.register(registerRequest);

		assertNotNull(result);
		assertEquals(registerRequest.getUsername(), result.getUsername());
		assertEquals(registerRequest.getEmail(), result.getEmail());

		verify(userRepository).existsByUsername(registerRequest.getUsername());
		verify(userRepository).existsByEmail(registerRequest.getEmail());
		verify(userRepository).save(any(User.class));
		verify(userCreditRepository).save(any(UserCredit.class));
	}

	@Test
	@DisplayName("测试用户注册 - 用户名已存在")
	public void testRegister_UsernameExists() {
		when(userRepository.existsByUsername(anyString())).thenReturn(true);

		assertThrows(BusinessException.class, () -> {
			userService.register(registerRequest);
		});

		verify(userRepository).existsByUsername(registerRequest.getUsername());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	@DisplayName("测试用户注册 - 邮箱已存在")
	public void testRegister_EmailExists() {
		when(userRepository.existsByUsername(anyString())).thenReturn(false);
		when(userRepository.existsByEmail(anyString())).thenReturn(true);

		assertThrows(BusinessException.class, () -> {
			userService.register(registerRequest);
		});

		verify(userRepository).existsByUsername(registerRequest.getUsername());
		verify(userRepository).existsByEmail(registerRequest.getEmail());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	@DisplayName("测试用户登录 - 成功")
	public void testLogin_Success() {
		Authentication authentication = mock(Authentication.class);
		when(authentication.isAuthenticated()).thenReturn(true);
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(authentication);
		when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));
		when(jwtUtils.generateToken(eq(testUser.getId()), anyString())).thenReturn("test-token");

		LoginResponseDTO result = userService.login(loginRequest);

		assertNotNull(result);
		assertEquals("test-token", result.getToken());
		assertNotNull(result.getUser());

		verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
		verify(userRepository).findByUsername(loginRequest.getUsername());
		verify(jwtUtils).generateToken(testUser.getId(), testUser.getUsername());
	}

	@Test
	@DisplayName("测试根据ID获取用户 - 成功")
	public void testGetUserById_Success() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

		UserDTO result = userService.getUserById(1L);

		assertNotNull(result);
		assertEquals(testUser.getId(), result.getId());
		assertEquals(testUser.getUsername(), result.getUsername());

		verify(userRepository).findById(1L);
	}

	@Test
	@DisplayName("测试根据ID获取用户 - 用户不存在")
	public void testGetUserById_NotFound() {
		when(userRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			userService.getUserById(999L);
		});

		verify(userRepository).findById(999L);
	}

	@Test
	@DisplayName("测试更新用户信息 - 成功")
	public void testUpdateUser_Success() {
		UserDTO userDTO = new UserDTO();
		userDTO.setPhone("13900139000");

		User existingUser = testUser;

		when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
		when(userRepository.save(any(User.class))).thenReturn(existingUser);

		UserDTO result = userService.updateUser(1L, userDTO);

		assertNotNull(result);

		verify(userRepository).findById(1L);
		verify(userRepository).save(any(User.class));
	}

	@Test
	@DisplayName("测试更新用户密码 - 成功")
	public void testUpdatePassword_Success() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
		when(passwordEncoder.encode(anyString())).thenReturn("newEncodedPassword");
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		userService.updatePassword(1L, "oldPassword", "newPassword");

		verify(userRepository).findById(1L);
		verify(passwordEncoder).matches("oldPassword", testUser.getPassword());
		verify(passwordEncoder).encode("newPassword");
		verify(userRepository).save(any(User.class));
	}

	@Test
	@DisplayName("测试更新用户密码 - 旧密码错误")
	public void testUpdatePassword_WrongOldPassword() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

		assertThrows(BusinessException.class, () -> {
			userService.updatePassword(1L, "wrongPassword", "newPassword");
		});

		verify(userRepository).findById(1L);
		verify(passwordEncoder).matches("wrongPassword", testUser.getPassword());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	@DisplayName("测试更新用户状态 - 成功")
	public void testUpdateUserStatus_Success() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		when(userRepository.save(any(User.class))).thenReturn(testUser);

		userService.updateUserStatus(1L, 0);

		assertEquals(0, testUser.getStatus());

		verify(userRepository).findById(1L);
		verify(userRepository).save(testUser);
	}

	@Test
	@DisplayName("测试删除用户 - 成功")
	public void testDeleteUser_Success() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
		doNothing().when(userRepository).delete(any(User.class));

		userService.deleteUser(1L);

		verify(userRepository).findById(1L);
		verify(userRepository).delete(testUser);
	}

	@Test
	@DisplayName("测试获取所有用户")
	public void testGetAllUsers() {
		List<User> users = Arrays.asList(testUser);

		when(userRepository.findAll()).thenReturn(users);

		List<User> result = userService.getAllUsers(null, null, null);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(userRepository).findAll();
	}

	@Test
	@DisplayName("测试获取用户统计数据")
	public void testGetUserStats() {
		List<User> allUsers = Arrays.asList(testUser);

		when(userRepository.count()).thenReturn(1L);
		when(userRepository.findAll()).thenReturn(allUsers);

		Map<String, Object> stats = userService.getUserStats();

		assertNotNull(stats);
		assertEquals(1L, stats.get("totalUsers"));

		verify(userRepository).count();
		verify(userRepository).findAll();
	}

	@Test
	@DisplayName("测试获取最近注册的用户")
	public void testGetRecentUsers() {
		List<User> users = Arrays.asList(testUser);

		when(userRepository.findAll()).thenReturn(users);

		List<User> result = userService.getRecentUsers(10);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(userRepository).findAll();
	}

	@Test
	@DisplayName("测试批量更新用户状态")
	public void testBatchUpdateUserStatus() {
		List<Long> userIds = Arrays.asList(1L, 2L);
		User user1 = testUser;
		User user2 = createTestUser();
		user2.setId(2L);

		when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
		when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		userService.batchUpdateUserStatus(userIds, 0);

		assertEquals(0, user1.getStatus());
		assertEquals(0, user2.getStatus());

		verify(userRepository, times(2)).findById(anyLong());
		verify(userRepository, times(2)).save(any(User.class));
	}

	@Test
	@DisplayName("测试批量删除用户")
	public void testBatchDeleteUsers() {
		List<Long> userIds = Arrays.asList(1L, 2L);
		User user1 = testUser;
		User user2 = createTestUser();
		user2.setId(2L);

		when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
		when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
		doNothing().when(userRepository).delete(any(User.class));

		userService.batchDeleteUsers(userIds);

		verify(userRepository, times(2)).findById(anyLong());
		verify(userRepository, times(2)).delete(any(User.class));
	}

	@Test
	@DisplayName("测试根据用户名加载用户")
	public void testLoadUserByUsername() {
		when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(testUser));

		org.springframework.security.core.userdetails.UserDetails result = userService.loadUserByUsername("testuser");

		assertNotNull(result);
		assertEquals(testUser.getUsername(), result.getUsername());

		verify(userRepository).findByUsername("testuser");
	}

	@Test
	@DisplayName("测试根据用户名加载用户 - 用户不存在")
	public void testLoadUserByUsername_NotFound() {
		when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

		assertThrows(UsernameNotFoundException.class, () -> {
			userService.loadUserByUsername("nonexistent");
		});

		verify(userRepository).findByUsername("nonexistent");
	}

	/**
	 * 创建测试用的用户
	 */
	private User createTestUser() {
		User user = new User();
		user.setId(1L);
		user.setUsername("testuser");
		user.setPassword("encodedPassword");
		user.setEmail("test@example.com");
		user.setPhone("13800138000");
		user.setRole("USER");
		user.setStatus(1);
		user.setCreatedAt(new Date());
		user.setUpdatedAt(new Date());
		return user;
	}

	/**
	 * 创建注册请求DTO
	 */
	private RegisterRequestDTO createRegisterRequest() {
		RegisterRequestDTO dto = new RegisterRequestDTO();
		dto.setUsername("testuser");
		dto.setPassword("password123");
		dto.setEmail("test@example.com");
		dto.setPhone("13800138000");
		dto.setCode("123456");
		return dto;
	}

	/**
	 * 创建登录请求DTO
	 */
	private LoginRequestDTO createLoginRequest() {
		LoginRequestDTO dto = new LoginRequestDTO();
		dto.setUsername("testuser");
		dto.setPassword("password123");
		return dto;
	}
}
