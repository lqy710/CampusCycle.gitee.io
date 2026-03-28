package com.campuscycle.controller;

import com.campuscycle.common.PageResult;
import com.campuscycle.dto.ProductDTO;
import com.campuscycle.service.AiDescriptionService;
import com.campuscycle.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 商品控制器测试
 * 测试商品管理相关的API接口
 */
@WebMvcTest(ProductController.class)
public class ProductControllerTest extends BaseControllerTest {

	@MockBean
	private ProductService productService;

	@MockBean
	private AiDescriptionService aiDescriptionService;

	@Test
	@DisplayName("测试获取所有商品列表")
	public void testGetAllProducts() throws Exception {
		ProductDTO product1 = createProductDTO(1L, "测试商品1", 100.0);
		ProductDTO product2 = createProductDTO(2L, "测试商品2", 200.0);
		List<ProductDTO> products = Arrays.asList(product1, product2);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.getAllProducts(any(Pageable.class))).thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/all")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray())
				.andExpect(jsonPath("$.data.content.length()").value(2));

		verify(productService).getAllProducts(any(Pageable.class));
	}

	@Test
	@DisplayName("测试根据ID获取商品")
	public void testGetProductById() throws Exception {
		ProductDTO product = createProductDTO(1L, "测试商品", 100.0);

		Mockito.when(productService.getProductById(1L)).thenReturn(product);
		Mockito.doNothing().when(productService).incrementViewCount(1L);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.id").value(1))
				.andExpect(jsonPath("$.data.name").value("测试商品"))
				.andExpect(jsonPath("$.data.price").value(100.0));

		verify(productService).getProductById(1L);
		verify(productService).incrementViewCount(1L);
	}

	@Test
	@DisplayName("测试搜索商品")
	public void testSearchProducts() throws Exception {
		ProductDTO product1 = createProductDTO(1L, "iPhone 13", 5000.0);
		ProductDTO product2 = createProductDTO(2L, "iPhone 12", 4000.0);
		List<ProductDTO> products = Arrays.asList(product1, product2);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.searchProducts(eq("iPhone"), any(Pageable.class))).thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/search")
				.param("keyword", "iPhone")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray())
				.andExpect(jsonPath("$.data.content.length()").value(2));

		verify(productService).searchProducts(eq("iPhone"), any(Pageable.class));
	}

	@Test
	@DisplayName("测试根据分类获取商品")
	public void testGetProductsByCategoryId() throws Exception {
		ProductDTO product = createProductDTO(1L, "分类商品", 100.0);
		List<ProductDTO> products = Collections.singletonList(product);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.getProductsByCategoryId(eq(1L), any(Pageable.class), isNull(), isNull(), isNull()))
				.thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/category/1")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray());

		verify(productService).getProductsByCategoryId(eq(1L), any(Pageable.class), isNull(), isNull(), isNull());
	}

	@Test
	@DisplayName("测试根据用户ID获取商品")
	public void testGetProductsByUserId() throws Exception {
		ProductDTO product = createProductDTO(1L, "用户商品", 100.0);
		List<ProductDTO> products = Collections.singletonList(product);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.getProductsByUserId(eq(1L), any(Pageable.class))).thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/user/1")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray());

		verify(productService).getProductsByUserId(eq(1L), any(Pageable.class));
	}

	@Test
	@DisplayName("测试更新商品状态")
	public void testUpdateProductStatus() throws Exception {
		Mockito.doNothing().when(productService).updateProductStatus(1L, 1);

		mockMvc.perform(MockMvcRequestBuilders.put("/api/products/1/status")
				.param("status", "1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200));

		verify(productService).updateProductStatus(1L, 1);
	}

	@Test
	@DisplayName("测试多维度筛选商品")
	public void testFilterProducts() throws Exception {
		ProductDTO product = createProductDTO(1L, "筛选商品", 150.0);
		List<ProductDTO> products = Collections.singletonList(product);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.filterProducts(
				eq(1L), eq(100.0), eq(200.0), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
				.thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/filter")
				.param("categoryId", "1")
				.param("minPrice", "100")
				.param("maxPrice", "200")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray());

		verify(productService).filterProducts(
				eq(1L), eq(100.0), eq(200.0), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class));
	}

	@Test
	@DisplayName("测试生成商品描述")
	public void testGenerateProductDescription() throws Exception {
		String generatedDescription = "这是一款高品质的商品，成色良好，性价比极高。";

		Mockito.when(aiDescriptionService.generate("电子产品", "九成新", "测试商品"))
				.thenReturn(generatedDescription);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/generate-description")
				.param("category", "电子产品")
				.param("condition", "九成新")
				.param("basicDesc", "测试商品")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data").value(generatedDescription));

		verify(aiDescriptionService).generate("电子产品", "九成新", "测试商品");
	}

	@Test
	@DisplayName("测试根据分类和关键词搜索商品")
	public void testSearchProductsByCategory() throws Exception {
		ProductDTO product = createProductDTO(1L, "分类搜索商品", 100.0);
		List<ProductDTO> products = Collections.singletonList(product);
		Page<ProductDTO> page = new PageImpl<>(products);
		PageResult<ProductDTO> pageResult = new PageResult<>(page);

		Mockito.when(productService.searchProductsByCategory(eq(1L), eq("测试"), any(Pageable.class)))
				.thenReturn(pageResult);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/products/category/1/search")
				.param("keyword", "测试")
				.param("page", "1")
				.param("size", "10")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.content").isArray());

		verify(productService).searchProductsByCategory(eq(1L), eq("测试"), any(Pageable.class));
	}

	/**
	 * 创建测试用的商品DTO
	 */
	private ProductDTO createProductDTO(Long id, String name, Double price) {
		ProductDTO dto = new ProductDTO();
		dto.setId(id);
		dto.setName(name);
		dto.setPrice(price);
		dto.setDescription("测试商品描述");
		dto.setCategoryId(1L);
		dto.setCategoryName("测试分类");
		dto.setUserId(1L);
		dto.setUserName("testuser");
		dto.setStatus(1);
		dto.setNewDegree("九成新");
		dto.setViewCount(0);
		return dto;
	}
}
