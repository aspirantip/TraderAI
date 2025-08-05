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

class FullCycleIntegrationTest {
    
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
    void testFullArbitrageCycle_ProfitableScenario() {
        // Настраиваем mock сервисы для прибыльного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Настраиваем mock ордера
        when(binanceService.placeBuyOrder("BTCUSDT", BigDecimal.valueOf(0.001)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder("ETHBTC", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_BYBIT_67890");
        when(mexcService.placeSellOrder("ETHUSDT", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("Найдена арбитражная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        System.out.println("Риск оценен как приемлемый");
        
        // Выполняем торговую операцию
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результат
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getBinanceOrderId());
        assertNotNull(result.getBybitOrderId());
        assertNotNull(result.getMexcOrderId());
        assertEquals(opportunity.getProfitability(), result.getProfitability());
        
        System.out.println("Арбитражная сделка успешно выполнена:");
        System.out.println("  Binance Order ID: " + result.getBinanceOrderId());
        System.out.println("  Bybit Order ID: " + result.getBybitOrderId());
        System.out.println("  MEXC Order ID: " + result.getMexcOrderId());
        System.out.println("  Прибыльность: " + result.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
    }
    
    @Test
    void testFullArbitrageCycle_UnprofitableScenario() {
        // Настраиваем mock сервисы для убыточного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1450.00")); // Убыток
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) <= 0);
        System.out.println("Найдена убыточная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertFalse(riskAcceptable);
        System.out.println("Риск оценен как неприемлемый - сделка отклонена");
    }
    
    @Test
    void testFullArbitrageCycle_PartialExecutionFailure() {
        // Настраиваем mock сервисы для прибыльного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Настраиваем mock ордера с частичным сбоем
        when(binanceService.placeBuyOrder("BTCUSDT", BigDecimal.valueOf(0.001)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder("ETHBTC", BigDecimal.valueOf(0.03)))
            .thenReturn(null); // Сбой при размещении ордера
        when(mexcService.placeSellOrder("ETHUSDT", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Выполняем полный цикл арбитража
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        
        // Проверяем, что возможность найдена
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("Найдена арбитражная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // Проверяем оценку рисков
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        System.out.println("Риск оценен как приемлемый");
        
        // Выполняем торговую операцию
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        
        // Проверяем результат - сделка должна быть неуспешной из-за сбоя
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertNull(result.getBybitOrderId());
        System.out.println("Сделка не выполнена из-за сбоя размещения ордера на Bybit");
    }
}
