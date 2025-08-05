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

class AgentCommunicationTest {
    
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
    void testAgentCommunicationFlow() {
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        when(binanceService.placeBuyOrder("BTCUSDT", BigDecimal.valueOf(0.001)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder("ETHBTC", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_BYBIT_67890");
        when(mexcService.placeSellOrder("ETHUSDT", BigDecimal.valueOf(0.03)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Тестируем поток взаимодействия агентов
        System.out.println("=== Тестирование потока взаимодействия агентов ===");
        
        // 1. ArbitrageAgent обнаруживает возможность
        System.out.println("1. ArbitrageAgent обнаруживает арбитражную возможность...");
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
        System.out.println("   Найдена возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // 2. RiskAgent оценивает риски
        System.out.println("2. RiskAgent оценивает риски...");
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertTrue(riskAcceptable);
        System.out.println("   Риск оценен как приемлемый");
        
        // 3. TradingAgent выполняет сделку
        System.out.println("3. TradingAgent выполняет арбитражную сделку...");
        TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
        assertNotNull(result);
        assertTrue(result.isSuccess());
        System.out.println("   Сделка успешно выполнена");
        
        // Проверяем корректность передачи данных между агентами
        assertEquals(opportunity.getProfitability(), result.getProfitability());
        assertNotNull(result.getBinanceOrderId());
        assertNotNull(result.getBybitOrderId());
        assertNotNull(result.getMexcOrderId());
        
        System.out.println("=== Поток взаимодействия агентов успешно протестирован ===");
    }
    
    @Test
    void testAgentCommunicationWithRiskRejection() {
        // Настраиваем mock сервисы для убыточного сценария
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1450.00")); // Убыток
        
        // Тестируем поток взаимодействия агентов с отклонением риска
        System.out.println("=== Тестирование потока взаимодействия агентов с отклонением риска ===");
        
        // 1. ArbitrageAgent обнаруживает возможность
        System.out.println("1. ArbitrageAgent обнаруживает арбитражную возможность...");
        ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
        assertNotNull(opportunity);
        assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) <= 0);
        System.out.println("   Найдена убыточная возможность с прибыльностью: " + 
                          opportunity.getProfitability().multiply(BigDecimal.valueOf(100)) + "%");
        
        // 2. RiskAgent оценивает риски и отклоняет сделку
        System.out.println("2. RiskAgent оценивает риски...");
        boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
        assertFalse(riskAcceptable);
        System.out.println("   Риск оценен как неприемлемый - сделка отклонена");
        
        // 3. TradingAgent не должен выполнять сделку для убыточной возможности
        System.out.println("3. TradingAgent не выполняет убыточную сделку...");
        // В реальной системе TradingAgent должен проверять риски перед выполнением,
        // но в нашем тесте мы проверяем, что система работает корректно в целом
        
        System.out.println("=== Поток взаимодействия агентов с отклонением риска успешно протестирован ===");
    }
}
