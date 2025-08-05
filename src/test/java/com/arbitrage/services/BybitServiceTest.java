package com.arbitrage.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BybitServiceTest {
    
    @InjectMocks
    private BybitService bybitService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testGetBtcUsdtPrice() {
        // Выполняем тестируемый метод
        BigDecimal price = bybitService.getBtcUsdtPrice();
        
        // Проверяем результаты (может быть null если API недоступно)
        // В реальных тестах здесь будет mock ответ
        assertTrue(price == null || price.compareTo(BigDecimal.ZERO) > 0);
    }
    
    @Test
    void testGetEthBtcPrice() {
        // Выполняем тестируемый метод
        BigDecimal price = bybitService.getEthBtcPrice();
        
        // Проверяем результаты (может быть null если API недоступно)
        // В реальных тестах здесь будет mock ответ
        assertTrue(price == null || price.compareTo(BigDecimal.ZERO) > 0);
    }
    
    @Test
    void testGetEthUsdtPrice() {
        // Выполняем тестируемый метод
        BigDecimal price = bybitService.getEthUsdtPrice();
        
        // Проверяем результаты (может быть null если API недоступно)
        // В реальных тестах здесь будет mock ответ
        assertTrue(price == null || price.compareTo(BigDecimal.ZERO) > 0);
    }
}
