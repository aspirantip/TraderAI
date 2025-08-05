package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class RiskAgentTest {
    
    @InjectMocks
    private RiskAgent riskAgent;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testEvaluateRisk_Acceptable() {
        // Создаем возможность с допустимым риском
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
        opportunity.setProfitability(new BigDecimal("0.015")); // 1.5% прибыльность
        opportunity.setRoute("BTC/USDT → ETH/BTC → ETH/USDT");
        
        // Выполняем тестируемый метод
        boolean result = riskAgent.evaluateRisk(opportunity);
        
        // Проверяем результаты
        assertTrue(result);
    }
    
    @Test
    void testEvaluateRisk_Unacceptable() {
        // Создаем возможность с недопустимым риском (убыток)
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
        opportunity.setProfitability(new BigDecimal("-0.005")); // -0.5% прибыльность
        opportunity.setRoute("BTC/USDT → ETH/BTC → ETH/USDT");
        
        // Выполняем тестируемый метод
        boolean result = riskAgent.evaluateRisk(opportunity);
        
        // Проверяем результаты
        assertFalse(result);
    }
    
    @Test
    void testEvaluateRisk_ZeroProfit() {
        // Создаем возможность с нулевой прибыльностью
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
        opportunity.setProfitability(BigDecimal.ZERO);
        opportunity.setRoute("BTC/USDT → ETH/BTC → ETH/USDT");
        
        // Выполняем тестируемый метод
        boolean result = riskAgent.evaluateRisk(opportunity);
        
        // Проверяем результаты
        assertFalse(result);
    }
}
