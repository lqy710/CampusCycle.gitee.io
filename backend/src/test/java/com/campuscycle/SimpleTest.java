package com.campuscycle;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 简单测试类 - 验证测试框架配置
 */
class SimpleTest {

	@Test
	@DisplayName("简单加法测试")
	void testAddition() {
		int result = 1 + 1;
		assertEquals(2, result);
	}

	@Test
	@DisplayName("字符串测试")
	void testString() {
		String str = "Hello";
		assertNotNull(str);
		assertEquals(5, str.length());
	}

	@Test
	@DisplayName("布尔值测试")
	void testBoolean() {
		assertTrue(true);
		assertFalse(false);
	}
}
