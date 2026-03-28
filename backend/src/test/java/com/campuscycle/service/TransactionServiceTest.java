package com.campuscycle.service;

import com.campuscycle.common.BusinessException;
import com.campuscycle.dto.CreateTransactionDTO;
import com.campuscycle.dto.TransactionDTO;
import com.campuscycle.entity.Product;
import com.campuscycle.entity.Transaction;
import com.campuscycle.entity.User;
import com.campuscycle.repository.CartItemRepository;
import com.campuscycle.repository.ProductRepository;
import com.campuscycle.repository.TransactionRepository;
import com.campuscycle.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 交易服务层测试
 * 测试交易管理的核心业务逻辑
 */
@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

	@Mock
	private TransactionRepository transactionRepository;

	@Mock
	private ProductRepository productRepository;

	@Mock
	private MessageService messageService;

	@Mock
	private CartItemRepository cartItemRepository;

	@InjectMocks
	private TransactionServiceImpl transactionService;

	private Transaction testTransaction;
	private Product testProduct;
	private User buyer;
	private User seller;

	@BeforeEach
	public void setUp() {
		buyer = createTestUser(1L, "buyer", "买家");
		seller = createTestUser(2L, "seller", "卖家");
		testProduct = createTestProduct(seller);
		testTransaction = createTestTransaction(testProduct, buyer, seller);
	}

	@Test
	@DisplayName("测试创建交易 - 成功")
	public void testCreateTransaction_Success() {
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(1L);
		createDTO.setPrice(100.0);
		createDTO.setDeliveryMethod(1);
		createDTO.setDeliveryAddress("测试地址");
		createDTO.setRemark("测试备注");

		Product product = testProduct;
		product.setStock(10);
		product.setLocked(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);
		when(productRepository.save(any(Product.class))).thenReturn(product);
		doNothing().when(messageService).sendMessage(any(), anyLong(), anyString(), anyLong());

		TransactionDTO result = transactionService.createTransaction(createDTO, buyer);

		assertNotNull(result);
		assertEquals(testTransaction.getId(), result.getId());

		verify(productRepository).findById(1L);
		verify(transactionRepository).save(any(Transaction.class));
		verify(productRepository).save(any(Product.class));
	}

	@Test
	@DisplayName("测试创建交易 - 商品不存在")
	public void testCreateTransaction_ProductNotFound() {
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(999L);

		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			transactionService.createTransaction(createDTO, buyer);
		});

		verify(productRepository).findById(999L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试创建交易 - 商品已下架")
	public void testCreateTransaction_ProductNotAvailable() {
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(1L);

		Product product = testProduct;
		product.setStatus(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		assertThrows(BusinessException.class, () -> {
			transactionService.createTransaction(createDTO, buyer);
		});

		verify(productRepository).findById(1L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试创建交易 - 不能购买自己的商品")
	public void testCreateTransaction_CannotBuyOwnProduct() {
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(1L);

		Product product = testProduct;
		product.setUser(buyer);
		product.setStatus(1);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		assertThrows(BusinessException.class, () -> {
			transactionService.createTransaction(createDTO, buyer);
		});

		verify(productRepository).findById(1L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试创建交易 - 库存不足")
	public void testCreateTransaction_OutOfStock() {
		CreateTransactionDTO createDTO = new CreateTransactionDTO();
		createDTO.setProductId(1L);

		Product product = testProduct;
		product.setStock(0);

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		assertThrows(BusinessException.class, () -> {
			transactionService.createTransaction(createDTO, buyer);
		});

		verify(productRepository).findById(1L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试更新交易状态 - 成功")
	public void testUpdateTransactionStatus_Success() {
		Transaction transaction = testTransaction;
		transaction.setStatus(0);

		when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
		when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

		TransactionDTO result = transactionService.updateTransactionStatus(1L, 1, seller);

		assertNotNull(result);

		verify(transactionRepository).findById(1L);
		verify(transactionRepository).save(transaction);
	}

	@Test
	@DisplayName("测试更新交易状态 - 交易不存在")
	public void testUpdateTransactionStatus_NotFound() {
		when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			transactionService.updateTransactionStatus(999L, 1, buyer);
		});

		verify(transactionRepository).findById(999L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试更新交易状态 - 无权限")
	public void testUpdateTransactionStatus_Unauthorized() {
		User otherUser = createTestUser(3L, "other", "其他用户");

		when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

		assertThrows(BusinessException.class, () -> {
			transactionService.updateTransactionStatus(1L, 1, otherUser);
		});

		verify(transactionRepository).findById(1L);
		verify(transactionRepository, never()).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试获取交易详情 - 成功")
	public void testGetTransactionById_Success() {
		when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

		TransactionDTO result = transactionService.getTransactionById(1L, buyer);

		assertNotNull(result);
		assertEquals(testTransaction.getId(), result.getId());

		verify(transactionRepository).findById(1L);
	}

	@Test
	@DisplayName("测试获取交易详情 - 交易不存在")
	public void testGetTransactionById_NotFound() {
		when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

		assertThrows(BusinessException.class, () -> {
			transactionService.getTransactionById(999L, buyer);
		});

		verify(transactionRepository).findById(999L);
	}

	@Test
	@DisplayName("测试获取买家的交易记录")
	public void testGetTransactionsByBuyer() {
		List<Transaction> transactions = Arrays.asList(testTransaction);

		when(transactionRepository.findByBuyerOrderByCreatedAtDesc(buyer)).thenReturn(transactions);

		List<TransactionDTO> result = transactionService.getTransactionsByBuyer(buyer);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(transactionRepository).findByBuyerOrderByCreatedAtDesc(buyer);
	}

	@Test
	@DisplayName("测试获取卖家的交易记录")
	public void testGetTransactionsBySeller() {
		List<Transaction> transactions = Arrays.asList(testTransaction);

		when(transactionRepository.findBySellerOrderByCreatedAtDesc(seller)).thenReturn(transactions);

		List<TransactionDTO> result = transactionService.getTransactionsBySeller(seller);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(transactionRepository).findBySellerOrderByCreatedAtDesc(seller);
	}

	@Test
	@DisplayName("测试获取买家指定状态的交易记录")
	public void testGetTransactionsByBuyerAndStatus() {
		List<Transaction> transactions = Arrays.asList(testTransaction);

		when(transactionRepository.findByBuyerAndStatusOrderByCreatedAtDesc(buyer, 1)).thenReturn(transactions);

		List<TransactionDTO> result = transactionService.getTransactionsByBuyerAndStatus(buyer, 1);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(transactionRepository).findByBuyerAndStatusOrderByCreatedAtDesc(buyer, 1);
	}

	@Test
	@DisplayName("测试获取卖家指定状态的交易记录")
	public void testGetTransactionsBySellerAndStatus() {
		List<Transaction> transactions = Arrays.asList(testTransaction);

		when(transactionRepository.findBySellerAndStatusOrderByCreatedAtDesc(seller, 1)).thenReturn(transactions);

		List<TransactionDTO> result = transactionService.getTransactionsBySellerAndStatus(seller, 1);

		assertNotNull(result);
		assertEquals(1, result.size());

		verify(transactionRepository).findBySellerAndStatusOrderByCreatedAtDesc(seller, 1);
	}

	@Test
	@DisplayName("测试获取交易统计数据")
	public void testGetTransactionStats() {
		when(transactionRepository.count()).thenReturn(10L);

		Map<String, Object> stats = transactionService.getTransactionStats();

		assertNotNull(stats);
		assertEquals(10L, stats.get("totalTransactions"));

		verify(transactionRepository).count();
	}

	@Test
	@DisplayName("测试批量更新交易状态")
	public void testBatchUpdateTransactionStatus() {
		List<Long> transactionIds = Arrays.asList(1L, 2L);
		Transaction t1 = testTransaction;
		Transaction t2 = createTestTransaction(testProduct, buyer, seller);
		t2.setId(2L);

		when(transactionRepository.findById(1L)).thenReturn(Optional.of(t1));
		when(transactionRepository.findById(2L)).thenReturn(Optional.of(t2));
		when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

		transactionService.batchUpdateTransactionStatus(transactionIds, 2);

		assertEquals(2, t1.getStatus());
		assertEquals(2, t2.getStatus());

		verify(transactionRepository, times(2)).findById(anyLong());
		verify(transactionRepository, times(2)).save(any(Transaction.class));
	}

	@Test
	@DisplayName("测试批量删除交易")
	public void testBatchDeleteTransactions() {
		List<Long> transactionIds = Arrays.asList(1L, 2L);
		Transaction t1 = testTransaction;
		Transaction t2 = createTestTransaction(testProduct, buyer, seller);
		t2.setId(2L);

		when(transactionRepository.findById(1L)).thenReturn(Optional.of(t1));
		when(transactionRepository.findById(2L)).thenReturn(Optional.of(t2));
		doNothing().when(transactionRepository).delete(any(Transaction.class));

		transactionService.batchDeleteTransactions(transactionIds);

		verify(transactionRepository, times(2)).findById(anyLong());
		verify(transactionRepository, times(2)).delete(any(Transaction.class));
	}

	/**
	 * 创建测试用的用户
	 */
	private User createTestUser(Long id, String username, String email) {
		User user = new User();
		user.setId(id);
		user.setUsername(username);
		user.setPassword("encodedPassword");
		user.setEmail(email);
		user.setStatus(1);
		return user;
	}

	/**
	 * 创建测试用的商品
	 */
	private Product createTestProduct(User seller) {
		Product product = new Product();
		product.setId(1L);
		product.setName("测试商品");
		product.setDescription("测试商品描述");
		product.setPrice(100.0);
		product.setStatus(1);
		product.setStock(10);
		product.setLocked(0);
		product.setUser(seller);
		product.setCreatedAt(new Date());
		return product;
	}

	/**
	 * 创建测试用的交易
	 */
	private Transaction createTestTransaction(Product product, User buyer, User seller) {
		Transaction transaction = new Transaction();
		transaction.setId(1L);
		transaction.setProduct(product);
		transaction.setBuyer(buyer);
		transaction.setSeller(seller);
		transaction.setPrice(100.0);
		transaction.setStatus(1);
		transaction.setDeliveryMethod(1);
		transaction.setDeliveryAddress("测试地址");
		transaction.setCreatedAt(new Date());
		return transaction;
	}
}
