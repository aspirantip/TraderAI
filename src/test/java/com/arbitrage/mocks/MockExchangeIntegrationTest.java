package com.arbitrage.mocks;

import com.arbitrage.agents.ArbitrageAgent;
import com.arbitrage.agents.RiskAgent;
import com.arbitrage.agents.TradingAgent;
import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.models.TradeResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class MockExchangeIntegrationTest {
    
    @Autowired
    private ArbitrageAgent arbitrageAgent;
    
    @Autowired
    private RiskAgent riskAgent;
    
    @Autowired
    private TradingAgent tradingAgent;
    
    @MockBean
    private MockBinanceService mockBinanceService;
    
    @MockBean
    private MockBybitService mockBybitService;
    
    @MockBean
    private MockMEXCService mockMexcService;
    
    @Test
    void testFullArbitrageCycle_Profitable() {
        // Настраиваем mock сервисы для прибыльного арбитража
        when(mockBinanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.0"));
        when(mockBybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mockMexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.0"));
        
        // Настраиваем mock ордера
        when(mockBinanceService.placeBuyOrder("BTCUSDT", new BigDecimal("0.001")))
            .thenReturn("MOCK_ORDER_1");
        when(mockBybitService.placeSellOrder("ETHBTC", new BigDecimal("0.03")))
            .thenReturn("MOCK_ORDER_2");
        when(mockMexcService.placeSellOrder("ETHUSDT", new BigDecimal("0.03")))
            .thenReturn("MOCK_ORDER_3");
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        
        // Выполняем торговую операцию
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результат
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getBinanceOrderId());
        assertNotNull(result.getBybitOrderId());
        assertNotNull(result.getMexcOrderId());
    }
    
    @Test
    void testFullArbitrageCycle_Unprofitable() {
        // Настраиваем mock сервисы для убыточного арбитража
        when(mockBinanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.0"));
        when(mockBybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mockMexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1450.0"));
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) <= 0);
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertFalse(riskAcceptable);
    }
    
    @Test
    void testFullArbitrageCycle_WithOrderFailure() {
        // Настраиваем mock сервисы для прибыльного арбитража
        when(mockBinanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.0"));
        when(mockBybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.05"));
        when(mockMexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.0"));
        
        // Настраиваем mock ордера с ошибкой
        when(mockBinanceService.placeBuyOrder("BTCUSDT", new BigDecimal("0.001")))
            .thenReturn(null); // Ошибка размещения ордера
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        
        // Выполняем торговую операцию
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результат
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertNull(result.getBinanceOrderId());
    }
}
