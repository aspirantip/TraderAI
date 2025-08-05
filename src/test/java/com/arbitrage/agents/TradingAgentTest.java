package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.models.TradeResult;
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

class TradingAgentTest {
    
    @Mock
    private BinanceService binanceService;
    
    @Mock
    private BybitService bybitService;
    
    @Mock
    private MEXCService mexcService;
    
    @InjectMocks
    private TradingAgent tradingAgent;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testExecuteArbitrageTrade_Successful() {
        // Подготавливаем mock данные
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
        opportunity.setProfitability(new BigDecimal("0.015")); // 1.5% прибыльность
        opportunity.setRoute("BTC/USDT → ETH/BTC → ETH/USDT");
        
        // Настраиваем mock сервисы для успешного выполнения
        when(binanceService.placeBuyOrder("BTCUSDT", new BigDecimal("0.001")))
            .thenReturn("123456789");
        when(bybitService.placeSellOrder("ETHBTC", new BigDecimal("0.03")))
            .thenReturn("987654321");
        when(mexcService.placeSellOrder("ETHUSDT", new BigDecimal("0.03")))
            .thenReturn("456789123");
        
        // Выполняем тестируемый метод
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результаты
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("123456789", result.getBinanceOrderId());
        assertEquals("987654321", result.getBybitOrderId());
        assertEquals("456789123", result.getMexcOrderId());
        assertEquals(new BigDecimal("0.015"), result.getProfitability());
    }
    
    @Test
    void testExecuteArbitrageTrade_Failure() {
        // Подготавливаем mock данные
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
        opportunity.setProfitability(new BigDecimal("0.015")); // 1.5% прибыльность
        opportunity.setRoute("BTC/USDT → ETH/BTC → ETH/USDT");
        
        // Настраиваем mock сервисы для неудачного выполнения
        when(binanceService.placeBuyOrder("BTCUSDT", new BigDecimal("0.001")))
            .thenReturn(null); // Ошибка размещения ордера
        
        // Выполняем тестируемый метод
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результаты
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertNull(result.getBinanceOrderId());
        assertNull(result.getBybitOrderId());
        assertNull(result.getMexcOrderId());
    }
    
    @Test
    void testExecuteArbitrageTrade_NullOpportunity() {
        // Выполняем тестируемый метод с null
        TradeResult result = tradingAgent.executeArbitrageTrade(null);
        
        // Проверяем результаты
        assertNull(result);
    }
}
