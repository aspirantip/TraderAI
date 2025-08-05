package com.arbitrage.integration;

import com.arbitrage.agents.ArbitrageAgent;
import com.arbitrage.agents.RiskAgent;
import com.arbitrage.agents.TradingAgent;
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

class ErrorHandlingTest {
    
    @Mock
    private BinanceService binanceService;
    
    @Mock
    private BybitService bybitService;
    
    @Mock
    private MEXCService mexcService;
    
    @InjectMocks
    private ArbitrageAgent arbitrageAgent;
    
    @InjectMocks
    private RiskAgent riskAgent;
    
    @InjectMocks
    private TradingAgent tradingAgent;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Внедряем mock сервисы в агенты
        arbitrageAgent.setBinanceService(binanceService);
        arbitrageAgent.setBybitService(bybitService);
        arbitrageAgent.setMexcService(mexcService);
        tradingAgent.setBinanceService(binanceService);
        tradingAgent.setBybitService(bybitService);
        tradingAgent.setMexcService(mexcService);
    }
    
    @Test
    void testApiConnectionErrorHandling() {
        // Настраиваем mock сервисы для симуляции ошибки соединения
        when(binanceService.getBtcUsdtPrice()).thenThrow(new RuntimeException("Connection timeout"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Тестируем обработку ошибок соединения
        System.out.println("=== Тестирование обработки ошибок соединения ===");
        
        try {
            ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
            // Если метод не выбросил исключение, проверяем, что возможность не создана
            assertNull(opportunity);
            System.out.println("   Ошибка соединения корректно обработана - возможность не создана");
        } catch (Exception e) {
            // Если метод выбросил исключение, проверяем, что это ожидаемое поведение
            assertTrue(e instanceof RuntimeException);
            assertEquals("Connection timeout", e.getMessage());
            System.out.println("   Ошибка соединения корректно обработана - исключение перехвачено");
        }
    }
    
    @Test
    void testOrderPlacementErrorHandling() {
        // Настраиваем mock сервисы для прибыльного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Настраиваем mock ордера с ошибкой размещения
        when(binanceService.placeBuyOrder("BTCUSDT", BigDecimal.valueOf(0.001)))
            .thenThrow(new RuntimeException("Insufficient funds"));
        
        // Тестируем обработку ошибок размещения ордеров
        System.out.println("=== Тестирование обработки ошибок размещения ордеров ===");
        
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("   Найдена арбитражная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        System.out.println("   Риск оценен как приемлемый");
        
        // Пытаемся выполнить сделку, которая должна завершиться ошибкой
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertNull(result.getBinanceOrderId());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("Insufficient funds"));
        System.out.println("   Ошибка размещения ордера корректно обработана: " + result.getErrorMessage());
    }
    
    @Test
    void testPartialOrderExecutionHandling() {
        // Настраиваем mock сервисы для прибыльного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Настраиваем mock ордера с частичным выполнением
        when(binanceService.placeBuyOrder("BTCUSDT", BigDecimal.valueOf(0.001)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder("ETHBTC", BigDecimal.valueOf(0.03)))
            .thenReturn(null); // Ордер не выполнен
        when(mexcService.placeSellOrder("ETHUSDT", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Тестируем обработку частичного выполнения ордеров
        System.out.println("=== Тестирование обработки частичного выполнения ордеров ===");
        
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("   Найдена арбитражная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        System.out.println("   Риск оценен как приемлемый");
        
        // Пытаемся выполнить сделку с частичным выполнением
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertNull(result.getBybitOrderId());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("Order placement failed"));
        System.out.println("   Частичное выполнение ордеров корректно обработано: " + result.getErrorMessage());
    }
}
