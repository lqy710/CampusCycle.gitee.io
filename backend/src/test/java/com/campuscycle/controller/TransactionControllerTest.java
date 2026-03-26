package com.campuscycle.controller;

import com.campuscycle.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 交易控制器测试
 */
@WebMvcTest(TransactionController.class)
public class TransactionControllerTest extends BaseControllerTest {

    @MockBean
    private TransactionService transactionService;

    @Test
    public void testGetAllTransactions() throws Exception {
        Mockito.when(transactionService.getAllTransactions(null, null, null))
                .thenReturn(new java.util.ArrayList<>());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetTransactionStats() throws Exception {
        Mockito.when(transactionService.getTransactionStats())
                .thenReturn(java.util.Map.of(
                        "totalTransactions", 100,
                        "todayCompletedOrders", 5
                ));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/transactions/stats")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
