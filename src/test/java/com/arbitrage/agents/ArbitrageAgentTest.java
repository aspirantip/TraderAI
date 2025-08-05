package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.services.BinanceService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArbitrageAgentTest {
    
    @Mock
    private BinanceService binanceService;
    
    @Mock
    private BybitService bybitService;
    
    @Mock
    private MEXCService mexcService;
    
    @InjectMocks
    private ArbitrageAgent arbitrageAgent;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCalculateArbitrageOpportunity_Profitable() {
        // Подготавливаем mock данные
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.0"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.0"));
        
        // Выполняем тестируемый метод
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем результаты
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        assertEquals("BTC/USDT → ETH/BTC → ETH/USDT", opportunity.getRoute());
    }
    
    @Test
    void testCalculateArbitrageOpportunity_Unprofitable() {
        // Подготавливаем mock данные для убыточного арбитража
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.0"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1450.0"));
        
        // Выполняем тестируемый метод
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем результаты
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) <= 0);
    }
    
    @Test
    void testCalculateArbitrageOpportunity_NullPrices() {
        // Подготавливаем mock данные с null ценами
        when(binanceService.getBtcUsdtPrice()).thenReturn(null);
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1500.0"));
        
        // Выполняем тестируемый метод
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем результаты
        assertNull(opportunity);
    }
}
