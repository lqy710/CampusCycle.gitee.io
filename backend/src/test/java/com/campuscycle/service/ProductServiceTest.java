package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.entity.Category;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CategoryRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.impl.ProductServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 商品服务层测试
 * 测试商品管理的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private TransactionRepository transactionRepository;

	@Mock
	private CampusService campusService;

	@Spy
	private ObjectMapper objectMapper = new ObjectMapper();

	@InjectMocks
	private ProductServiceImpl productService;

	private Product testProduct;
	private Category testCategory;
	private User testUser;

	@BeforeEach
	public void setUp() {
		testCategory = createTestCategory();
		testUser = createTestUser();
		testProduct = createTestProduct();
	}

	@Test
	@DisplayName("测试根据ID获取商品 - 成功")
	public void testGetProductById_Success() {
		when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

		ProductDTO result = productService.getProductById(1L);

		assertNotNull(result);
		assertEquals(testProduct.getId(), result.getId());
		assertEquals(testProduct.getName(), result.getName());
		assertEquals(testProduct.getPrice(), result.getPrice());

		verify(productRepository).findById(1L);
	}

	@Test
	@DisplayName("测试根据ID获取商品 - 商品不存在")
	public void testGetProductById_NotFound() {
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			productService.getProductById(999L);
		});

		verify(productRepository).findById(999L);
	}

	@Test
	@DisplayName("测试创建商品 - 成功")
	public void testCreateProduct_Success() {
		ProductDTO productDTO = createProductDTO();
		Category category = testCategory;
		User user = testUser;

		when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(category));
		when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
		when(productRepository.save(any(Product.class))).thenReturn(testProduct);

		mockSecurityContext(user.getUsername());

		ProductDTO result = productService.createProduct(productDTO);

		assertNotNull(result);
		assertEquals(productDTO.getName(), result.getName());
		assertEquals(productDTO.getPrice(), result.getPrice());

		verify(categoryRepository).findById(anyLong());
		verify(userRepository).findByUsername(anyString());
		verify(productRepository).save(any(Product.class));

		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("测试创建商品 - 分类不存在")
	public void testCreateProduct_CategoryNotFound() {
		ProductDTO productDTO = createProductDTO();

		when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

		mockSecurityContext("testuser");

		assertThrows(BusinessException.class, () -> {
			productService.createProduct(productDTO);
		});

		verify(categoryRepository).findById(anyLong());
		verify(productRepository, never()).save(any(Product.class));

		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("测试更新商品 - 成功")
	public void testUpdateProduct_Success() {
		ProductDTO productDTO = new ProductDTO();
		productDTO.setName("更新后的商品");
		productDTO.setPrice(150.0);
		productDTO.setCategoryId(1L);

		Product existingProduct = testProduct;

		when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
		when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

		ProductDTO result = productService.updateProduct(1L, productDTO, null, false, 1L);

		assertNotNull(result);
		assertEquals("更新后的商品", result.getName());

		verify(productRepository).findById(1L);
		verify(productRepository).save(any(Product.class));
	}

	@Test
	@DisplayName("测试更新商品 - 无权限")
	public void testUpdateProduct_Unauthorized() {
		ProductDTO productDTO = new ProductDTO();
		productDTO.setName("更新后的商品");

		Product existingProduct = testProduct;
		User otherUser = createTestUser();
		otherUser.setId(2L);
		existingProduct.setUser(otherUser);

		when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));

		assertThrows(BusinessException.class, () -> {
			productService.updateProduct(1L, productDTO, null, false, 1L);
		});

		verify(productRepository).findById(1L);
		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	@DisplayName("测试删除商品 - 成功")
	public void testDeleteProduct_Success() {
		Product existingProduct = testProduct;

		when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
		when(transactionRepository.findByProduct(any(Product.class))).thenReturn(new ArrayList<>());
		doNothing().when(productRepository).delete(existingProduct);

		productService.deleteProduct(1L, 1L);

		verify(productRepository).findById(1L);
		verify(transactionRepository).findByProduct(existingProduct);
		verify(productRepository).delete(existingProduct);
	}

	@Test
	@DisplayName("测试删除商品 - 商品不存在")
	public void testDeleteProduct_NotFound() {
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			productService.deleteProduct(999L, 1L);
		});

		verify(productRepository).findById(999L);
		verify(productRepository, never()).delete(any(Product.class));
	}

	@Test
	@DisplayName("测试删除商品 - 无权限")
	public void testDeleteProduct_Unauthorized() {
		Product existingProduct = testProduct;
		User otherUser = createTestUser();
		otherUser.setId(2L);
		existingProduct.setUser(otherUser);

		when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));

		assertThrows(BusinessException.class, () -> {
			productService.deleteProduct(1L, 1L);
		});

		verify(productRepository).findById(1L);
		verify(productRepository, never()).delete(any(Product.class));
	}

	@Test
	@DisplayName("测试更新商品状态 - 成功")
	public void testUpdateProductStatus_Success() {
		Product existingProduct = testProduct;

		when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
		when(productRepository.save(any(Product.class))).thenReturn(existingProduct);

		productService.updateProductStatus(1L, 1);

		verify(productRepository).findById(1L);
		verify(productRepository).save(existingProduct);
	}

	@Test
	@DisplayName("测试更新商品状态 - 商品不存在")
	public void testUpdateProductStatus_NotFound() {
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			productService.updateProductStatus(999L, 1);
		});

		verify(productRepository).findById(999L);
	}

	@Test
	@DisplayName("测试搜索商品")
	public void testSearchProducts() {
		List<Product> products = Arrays.asList(testProduct);
		Pageable pageable = PageRequest.of(0, 10);

		when(productRepository.findByStatusIn(anyList())).thenReturn(products);

		PageResult<ProductDTO> result = productService.searchProducts("测试", pageable);

		assertNotNull(result);
		assertEquals(1, result.getList().size());

		verify(productRepository).findByStatusIn(anyList());
	}

	@Test
	@DisplayName("测试搜索商品 - 空关键词")
	public void testSearchProducts_EmptyKeyword() {
		Pageable pageable = PageRequest.of(0, 10);

		PageResult<ProductDTO> result = productService.searchProducts("", pageable);

		assertNotNull(result);
		assertTrue(result.getList().isEmpty());

		verify(productRepository, never()).findByStatusIn(anyList());
	}

	@Test
	@DisplayName("测试获取待审核商品")
	public void testGetPendingProducts() {
		List<Product> pendingProducts = Arrays.asList(testProduct);
		testProduct.setStatus(0);

		when(productRepository.findByStatus(0)).thenReturn(pendingProducts);

		List<ProductDTO> result = productService.getPendingProducts();

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(productRepository).findByStatus(0);
	}

	@Test
	@DisplayName("测试审核通过商品")
	public void testApproveProduct() {
		Product pendingProduct = testProduct;
		pendingProduct.setStatus(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(pendingProduct));
		when(productRepository.save(any(Product.class))).thenReturn(pendingProduct);

		productService.approveProduct(1L);

		assertEquals(1, pendingProduct.getStatus());

		verify(productRepository).findById(1L);
		verify(productRepository).save(pendingProduct);
	}

	@Test
	@DisplayName("测试拒绝商品")
	public void testRejectProduct() {
		Product pendingProduct = testProduct;
		pendingProduct.setStatus(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(pendingProduct));
		when(productRepository.save(any(Product.class))).thenReturn(pendingProduct);

		productService.rejectProduct(1L);

		assertEquals(-1, pendingProduct.getStatus());

		verify(productRepository).findById(1L);
		verify(productRepository).save(pendingProduct);
	}

	@Test
	@DisplayName("测试批量审核通过商品")
	public void testBatchApproveProducts() {
		List<Long> productIds = Arrays.asList(1L, 2L);
		Product product1 = createTestProduct();
		product1.setId(1L);
		product1.setStatus(0);
		Product product2 = createTestProduct();
		product2.setId(2L);
		product2.setStatus(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
		when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

		productService.batchApproveProducts(productIds);

		assertEquals(1, product1.getStatus());
		assertEquals(1, product2.getStatus());

		verify(productRepository, times(2)).findById(anyLong());
		verify(productRepository, times(2)).save(any(Product.class));
	}

	@Test
	@DisplayName("测试批量拒绝商品")
	public void testBatchRejectProducts() {
		List<Long> productIds = Arrays.asList(1L, 2L);
		Product product1 = createTestProduct();
		product1.setId(1L);
		product1.setStatus(0);
		Product product2 = createTestProduct();
		product2.setId(2L);
		product2.setStatus(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
		when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

		productService.batchRejectProducts(productIds);

		assertEquals(-1, product1.getStatus());
		assertEquals(-1, product2.getStatus());

		verify(productRepository, times(2)).findById(anyLong());
		verify(productRepository, times(2)).save(any(Product.class));
	}

	@Test
	@DisplayName("测试增加商品浏览量")
	public void testIncrementViewCount() {
		testProduct.setViewCount(10);

		when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
		when(productRepository.save(any(Product.class))).thenReturn(testProduct);

		productService.incrementViewCount(1L);

		assertEquals(11, testProduct.getViewCount());

		verify(productRepository).findById(1L);
		verify(productRepository).save(testProduct);
	}

	@Test
	@DisplayName("测试获取商品统计数据")
	public void testGetProductStats() {
		List<Product> allProducts = new ArrayList<>();
		Product p1 = createTestProduct();
		p1.setStatus(0);
		p1.setCreatedAt(new Date());
		Product p2 = createTestProduct();
		p2.setId(2L);
		p2.setStatus(1);
		p2.setCreatedAt(new Date(System.currentTimeMillis() - 86400000));
		allProducts.add(p1);
		allProducts.add(p2);

		when(productRepository.count()).thenReturn(2L);
		when(productRepository.findAll()).thenReturn(allProducts);

		Map<String, Object> stats = productService.getProductStats();

		assertNotNull(stats);
		assertEquals(2L, stats.get("totalProducts"));

		verify(productRepository).count();
		verify(productRepository).findAll();
	}

	@Test
	@DisplayName("测试设置商品推荐状态")
	public void testSetProductFeatured() {
		when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
		when(productRepository.save(any(Product.class))).thenReturn(testProduct);

		productService.setProductFeatured(1L, 1);

		assertEquals(1, testProduct.getIsFeatured());

		verify(productRepository).findById(1L);
		verify(productRepository).save(testProduct);
	}

	/**
	 * 创建测试用的商品实体
	 */
	private Product createTestProduct() {
		Product product = new Product();
		product.setId(1L);
		product.setName("测试商品");
		product.setDescription("测试商品描述");
		product.setPrice(100.0);
		product.setOriginalPrice(150.0);
		product.setStatus(1);
		product.setNewDegree("九成新");
		product.setViewCount(0);
		product.setCategory(testCategory);
		product.setUser(testUser);
		product.setCreatedAt(new Date());
		product.setUpdatedAt(new Date());
		return product;
	}

	/**
	 * 创建测试用的分类
	 */
	private Category createTestCategory() {
		Category category = new Category();
		category.setId(1L);
		category.setName("电子产品");
		return category;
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
		user.setStatus(1);
		user.setRole("USER");
		return user;
	}

	/**
	 * 创建测试用的商品DTO
	 */
	private ProductDTO createProductDTO() {
		ProductDTO dto = new ProductDTO();
		dto.setName("新商品");
		dto.setDescription("新商品描述");
		dto.setPrice(100.0);
		dto.setCategoryId(1L);
		dto.setNewDegree("九成新");
		dto.setUserId(1L);
		return dto;
	}

	/**
	 * 模拟安全上下文
	 */
	private void mockSecurityContext(String username) {
		Authentication authentication = mock(Authentication.class);
		when(authentication.getPrincipal()).thenReturn(username);

		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getAuthentication()).thenReturn(authentication);

		SecurityContextHolder.setContext(securityContext);
	}
}
