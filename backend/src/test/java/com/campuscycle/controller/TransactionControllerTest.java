package com.campuscycle.controller;

import com.campuscycle.dto.CreateTransactionDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 交易控制器测试
 * 测试交易管理相关的API接口
 */
@WebMvcTest(TransactionController.class)
public class TransactionControllerTest extends BaseControllerTest {

	@MockBean
	private TransactionService transactionService;

	@Test
	@DisplayName("测试创建交易")
	public void testCreateTransaction() throws Exception {
		TransactionDTO transactionDTO = createTransactionDTO();
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(1L);
		createDTO.setDeliveryMethod(1);

		Mockito.when(transactionService.createTransaction(any(CreateTransactionDTO.class), any())).thenReturn(transactionDTO);

		mockMvc.perform(MockMvcRequestBuilders.post("/api/transactions")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createDTO)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.id").value(1));

		verify(transactionService).createTransaction(any(CreateTransactionDTO.class), any());
	}

	@Test
	@DisplayName("测试更新交易状态")
	public void testUpdateTransactionStatus() throws Exception {
		TransactionDTO transactionDTO = createTransactionDTO();
		transactionDTO.setStatus(2);

		Mockito.when(transactionService.updateTransactionStatus(eq(1L), eq(2), any())).thenReturn(transactionDTO);

		mockMvc.perform(MockMvcRequestBuilders.put("/api/transactions/1/status")
				.param("status", "2")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200));

		verify(transactionService).updateTransactionStatus(eq(1L), eq(2), any());
	}

	@Test
	@DisplayName("测试获取交易详情")
	public void testGetTransactionById() throws Exception {
		TransactionDTO transactionDTO = createTransactionDTO();

		Mockito.when(transactionService.getTransactionById(eq(1L), any())).thenReturn(transactionDTO);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data.id").value(1));

		verify(transactionService).getTransactionById(eq(1L), any());
	}

	@Test
	@DisplayName("测试获取买家的交易记录")
	public void testGetTransactionsByBuyer() throws Exception {
		List<TransactionDTO> transactions = Arrays.asList(createTransactionDTO());

		Mockito.when(transactionService.getTransactionsByBuyer(any())).thenReturn(transactions);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/buyer")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data").isArray());

		verify(transactionService).getTransactionsByBuyer(any());
	}

	@Test
	@DisplayName("测试获取卖家的交易记录")
	public void testGetTransactionsBySeller() throws Exception {
		List<TransactionDTO> transactions = Arrays.asList(createTransactionDTO());

		Mockito.when(transactionService.getTransactionsBySeller(any())).thenReturn(transactions);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/seller")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data").isArray());

		verify(transactionService).getTransactionsBySeller(any());
	}

	@Test
	@DisplayName("测试获取买家指定状态的交易记录")
	public void testGetTransactionsByBuyerAndStatus() throws Exception {
		List<TransactionDTO> transactions = Arrays.asList(createTransactionDTO());

		Mockito.when(transactionService.getTransactionsByBuyerAndStatus(any(), eq(1))).thenReturn(transactions);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/buyer/status")
				.param("status", "1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data").isArray());

		verify(transactionService).getTransactionsByBuyerAndStatus(any(), eq(1));
	}

	@Test
	@DisplayName("测试获取卖家指定状态的交易记录")
	public void testGetTransactionsBySellerAndStatus() throws Exception {
		List<TransactionDTO> transactions = Arrays.asList(createTransactionDTO());

		Mockito.when(transactionService.getTransactionsBySellerAndStatus(any(), eq(1))).thenReturn(transactions);

		mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/seller/status")
				.param("status", "1")
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value(200))
				.andExpect(jsonPath("$.data").isArray());

		verify(transactionService).getTransactionsBySellerAndStatus(any(), eq(1));
	}

	/**
	 * 创建测试用的交易DTO
	 */
	private TransactionDTO createTransactionDTO() {
		TransactionDTO dto = new TransactionDTO();
		dto.setId(1L);
		dto.setProductId(1L);
		dto.setProductName("测试商品");
		dto.setBuyerId(1L);
		dto.setBuyerName("买家");
		dto.setSellerId(2L);
		dto.setSellerName("卖家");
		dto.setPrice(100.0);
		dto.setStatus(1);
		dto.setDeliveryMethod(1);
		return dto;
	}
}
